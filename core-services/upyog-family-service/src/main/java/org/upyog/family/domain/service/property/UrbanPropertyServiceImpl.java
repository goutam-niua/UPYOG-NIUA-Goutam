package org.upyog.family.domain.service.property;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.response.ResponseInfo;
import org.egov.tracer.model.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.persistence.repository.MemberPropertyRepository;
import org.upyog.family.persistence.repository.OtpClient;
import org.upyog.family.persistence.repository.PropertyServiceClient;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.MaskUtils;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateRequest;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateResponse;
import org.upyog.family.web.contract.property.UrbanPropertyInfo;
import org.upyog.family.web.contract.property.UrbanPropertyOtpRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyResponse;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Service implementation managing urban property linking, OTP verification lifecycle,
 * and single-use consent token management in UPYOG.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class UrbanPropertyServiceImpl implements UrbanPropertyService {

    private final PropertyServiceClient propertyServiceClient;
    private final MemberPropertyRepository memberPropertyRepository;
    private final PropertyOtpSessionRegistry sessionRegistry;
    private final PropertyOwnershipValidator ownershipValidator;
    private final OtpClient otpClient;
    private final FamilyConfiguration configuration;

    /**
     * Constructs {@link UrbanPropertyServiceImpl} with required collaborators.
     *
     * @param propertyServiceClient client querying property-services for assessments and owners
     * @param memberPropertyRepository repository checking existing property linkages in database
     * @param sessionRegistry registry storing OTP challenges and verified consent tokens
     * @param ownershipValidator validator enforcing ownership capacity and linking rules
     * @param otpClient client managing OTP dispatch and validation
     * @param configuration configuration properties for property OTP and consent policies
     */
    @Autowired
    public UrbanPropertyServiceImpl(PropertyServiceClient propertyServiceClient,
                                    MemberPropertyRepository memberPropertyRepository,
                                    PropertyOtpSessionRegistry sessionRegistry,
                                    PropertyOwnershipValidator ownershipValidator,
                                    OtpClient otpClient,
                                    FamilyConfiguration configuration) {
        this.propertyServiceClient = Objects.requireNonNull(propertyServiceClient, "PropertyServiceClient is required");
        this.memberPropertyRepository = Objects.requireNonNull(memberPropertyRepository, "MemberPropertyRepository is required");
        this.sessionRegistry = Objects.requireNonNull(sessionRegistry, "PropertyOtpSessionRegistry is required");
        this.ownershipValidator = Objects.requireNonNull(ownershipValidator, "PropertyOwnershipValidator is required");
        this.otpClient = Objects.requireNonNull(otpClient, "OtpClient is required");
        this.configuration = Objects.requireNonNull(configuration, "FamilyConfiguration is required");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UrbanPropertyOtpResponse sendUrbanPropertyOtp(UrbanPropertyOtpRequest request) {
        if (request == null || StringUtils.isBlank(request.getTenantId()) || StringUtils.isBlank(request.getPropertyId())) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_OTP_REQUEST, FamilyConstants.MSG_INVALID_PROPERTY_OTP_REQUEST);
        }

        String tenantId = request.getTenantId().trim();
        String propertyId = request.getPropertyId().trim();
        RequestInfo requestInfo = request.getRequestInfo();
        String callerUuid = requestInfo != null && requestInfo.getUserInfo() != null ? requestInfo.getUserInfo().getUuid() : null;

        // Rate limiting pre-check
        if (!sessionRegistry.isOtpDispatchAllowed(callerUuid, propertyId, null)) {
            log.warn("[URBAN-PROPERTY-SERVICE] Rate limit exceeded for OTP send on property: {} by caller: {}", propertyId, callerUuid);
            throw new CustomException(FamilyConstants.ERROR_OTP_RATE_LIMIT_EXCEEDED, FamilyConstants.MSG_OTP_RATE_LIMIT_EXCEEDED_PROPERTY);
        }

        log.info("[URBAN-PROPERTY-SERVICE] Validating property ownership and linkage before sending OTP for ID: {}", propertyId);

        UrbanPropertyInfo property = propertyServiceClient.fetchPropertyById(tenantId, propertyId, requestInfo);
        if (property == null) {
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_NOT_FOUND, FamilyConstants.MSG_NO_MUNICIPAL_PROPERTY_FOUND_PREFIX + propertyId);
        }

        List<Map<String, Object>> linkedMembers = memberPropertyRepository.findActiveLinkedMembersForUrbanProperty(tenantId, propertyId);
        if (linkedMembers == null) {
            linkedMembers = Collections.emptyList();
        }

        String targetOwnerMobile = ownershipValidator.validateAndResolveTargetOwnerMobile(
                property, linkedMembers, callerUuid, request.getOwnerMobileNumber(), requestInfo);

        if (!sessionRegistry.tryReserveOtpDispatchSlot(callerUuid, propertyId, targetOwnerMobile)) {
            log.warn("[URBAN-PROPERTY-SERVICE] Rate limit exceeded on dispatch slot for property: {}, mobile: {}",
                    propertyId, MaskUtils.maskMobile(targetOwnerMobile));
            throw new CustomException(FamilyConstants.ERROR_OTP_RATE_LIMIT_EXCEEDED, FamilyConstants.MSG_OTP_RATE_LIMIT_EXCEEDED_GENERIC);
        }

        String referenceId = FamilyConstants.PREFIX_PROP_REF + UUID.randomUUID().toString().substring(0, 8);
        try {
            otpClient.sendOtp(targetOwnerMobile, tenantId, requestInfo);
        } catch (Exception e) {
            sessionRegistry.releaseOtpDispatchSlot(callerUuid, propertyId, targetOwnerMobile);
            log.error("[URBAN-PROPERTY-SERVICE] Failed to dispatch OTP to owner: {}", e.getMessage());
            throw new CustomException(FamilyConstants.ERROR_OTP_DISPATCH_FAILED, FamilyConstants.MSG_OTP_DISPATCH_FAILED_PREFIX + e.getMessage());
        }

        Long ttlMs = configuration.getPropertyOtpReferenceTtlMs();
        if (ttlMs == null) {
            throw new CustomException(FamilyConstants.ERROR_CONFIGURATION_ERROR, FamilyConstants.MSG_CONFIG_PROPERTY_OTP_TTL_MANDATORY);
        }
        Integer maxAttempts = configuration.getPropertyOtpVerifyMaxAttempts();
        if (maxAttempts == null) {
            throw new CustomException(FamilyConstants.ERROR_CONFIGURATION_ERROR, FamilyConstants.MSG_CONFIG_PROPERTY_OTP_MAX_ATTEMPTS_MANDATORY);
        }

        sessionRegistry.registerChallenge(referenceId, propertyId, tenantId, targetOwnerMobile, callerUuid, ttlMs, maxAttempts);

        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return UrbanPropertyOtpResponse.builder()
                .responseInfo(responseInfo)
                .referenceId(referenceId)
                .propertyId(propertyId)
                .maskedMobileNumber(MaskUtils.maskMobile(targetOwnerMobile))
                .message(FamilyConstants.MSG_OTP_SENT_SUCCESS_TO_OWNER)
                .build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UrbanPropertyOtpVerifyResponse verifyUrbanPropertyOtp(UrbanPropertyOtpVerifyRequest request) {
        if (request == null || StringUtils.isBlank(request.getPropertyId())
                || StringUtils.isBlank(request.getReferenceId()) || StringUtils.isBlank(request.getOtp())) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_OTP_VERIFY_REQUEST, FamilyConstants.MSG_INVALID_OTP_VERIFY_REQUEST);
        }

        String tenantId = request.getTenantId() != null ? request.getTenantId().trim() : "";
        String propertyId = request.getPropertyId().trim();
        String referenceId = request.getReferenceId().trim();
        String submittedOtp = request.getOtp().trim();

        log.info("[URBAN-PROPERTY-SERVICE] Verifying OTP for reference: {}, property: {}",
                MaskUtils.maskIdentifier(referenceId), propertyId);

        UrbanPropertyOtpSessionRegistry.OtpChallenge challenge =
                sessionRegistry.resolveActiveChallenge(referenceId, propertyId, tenantId);
        if (challenge == null) {
            log.warn("[URBAN-PROPERTY-SERVICE] No active OTP challenge found or session expired for reference: {}",
                    MaskUtils.maskIdentifier(referenceId));
            throw new CustomException(FamilyConstants.ERROR_INVALID_OTP_SESSION, FamilyConstants.MSG_INVALID_OTP_SESSION);
        }

        boolean otpValid = otpClient.validateOtp(
                challenge.getMobileNumber(), submittedOtp, tenantId, referenceId, request.getRequestInfo());

        if (!otpValid) {
            int attempts = sessionRegistry.recordFailedAttempt(referenceId);
            if (attempts >= challenge.getMaxAttempts() || challenge.isExhausted()) {
                sessionRegistry.invalidateChallenge(referenceId);
                log.warn("[URBAN-PROPERTY-SERVICE] Reference {} exhausted max OTP attempts", MaskUtils.maskIdentifier(referenceId));
                throw new CustomException(FamilyConstants.ERROR_MAX_OTP_ATTEMPTS_EXCEEDED, FamilyConstants.MSG_MAX_OTP_ATTEMPTS_EXCEEDED);
            }
            throw new CustomException(FamilyConstants.ERROR_INVALID_OTP, FamilyConstants.MSG_INVALID_OTP);
        }

        sessionRegistry.invalidateChallenge(referenceId);

        String consentToken = FamilyConstants.PREFIX_PROP_CONSENT + UUID.randomUUID();
        Long ttlMs = configuration.getPropertyConsentTokenTtlMs();
        if (ttlMs == null) {
            throw new CustomException(FamilyConstants.ERROR_CONFIGURATION_ERROR, FamilyConstants.MSG_CONFIG_PROPERTY_CONSENT_TTL_MANDATORY);
        }
        long expiresAt = System.currentTimeMillis() + ttlMs;

        sessionRegistry.registerConsentToken(consentToken, propertyId, tenantId, challenge.getMobileNumber(),
                challenge.getCallerUuid(), ttlMs);

        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return UrbanPropertyOtpVerifyResponse.builder()
                .responseInfo(responseInfo)
                .verified(true)
                .propertyConsentToken(consentToken)
                .propertyId(propertyId)
                .tenantId(tenantId)
                .expiresAt(expiresAt)
                .message(FamilyConstants.MSG_PROPERTY_OWNERSHIP_VERIFIED_SUCCESS)
                .build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UrbanPropertyConsentValidateResponse validateConsentToken(UrbanPropertyConsentValidateRequest request) {
        if (request == null || StringUtils.isBlank(request.getPropertyId())) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_CONSENT_VALIDATE_REQUEST, FamilyConstants.MSG_PROPERTY_ID_MANDATORY);
        }
        boolean valid = validatePropertyConsentToken(request.getPropertyId(), request.getConsentToken());
        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return UrbanPropertyConsentValidateResponse.builder()
                .responseInfo(responseInfo)
                .valid(valid)
                .propertyId(request.getPropertyId())
                .message(valid ? FamilyConstants.MSG_CONSENT_TOKEN_VALID : FamilyConstants.MSG_CONSENT_TOKEN_INVALID)
                .build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean validatePropertyConsentToken(String propertyId, String consentToken) {
        return sessionRegistry.validateConsentToken(propertyId, consentToken);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean consumeConsentToken(String propertyId, String consentToken, String callerUuid, String tenantId) {
        return sessionRegistry.consumeConsentToken(propertyId, consentToken, callerUuid, tenantId);
    }
}
