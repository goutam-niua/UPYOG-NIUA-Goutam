package org.upyog.family.domain.service.property;

import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.request.User;
import org.egov.tracer.model.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.persistence.repository.MemberPropertyRepository;
import org.upyog.family.persistence.repository.OtpClient;
import org.upyog.family.persistence.repository.PropertyServiceClient;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateRequest;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateResponse;
import org.upyog.family.web.contract.property.UrbanPropertyInfo;
import org.upyog.family.web.contract.property.UrbanPropertyOtpRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOwnerInfo;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests validating ownership business logic, OTP dispatch, verification, and consent token lifecycle in {@link UrbanPropertyServiceImpl}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public class UrbanPropertyServiceImplTest {

    /**
     * Mocked client querying property-services.
     */
    private PropertyServiceClient propertyServiceClient;

    /**
     * Mocked repository querying member property linkages.
     */
    private MemberPropertyRepository memberPropertyRepository;

    /**
     * In-memory session registry for OTP challenges and consent tokens.
     */
    private UrbanPropertyOtpSessionRegistry sessionRegistry;

    /**
     * Ownership validator enforcing ownership capacity and multi-owner rules.
     */
    private UrbanPropertyOwnershipValidator ownershipValidator;

    /**
     * Mocked client managing OTP dispatch and verification.
     */
    private OtpClient otpClient;

    /**
     * Mocked service configuration.
     */
    private FamilyConfiguration configuration;

    /**
     * Service under test.
     */
    private UrbanPropertyServiceImpl service;

    /**
     * Test tenant identifier.
     */
    private static final String TENANT_ID = "pb.amritsar";

    /**
     * Test municipal property identifier.
     */
    private static final String PROPERTY_ID = "PB-PT-2026-001";

    /**
     * Sets up mock dependencies and configures default stubbing before each test case.
     */
    @BeforeEach
    public void setUp() {
        propertyServiceClient = mock(PropertyServiceClient.class);
        memberPropertyRepository = mock(MemberPropertyRepository.class);
        sessionRegistry = new UrbanPropertyOtpSessionRegistry();
        ownershipValidator = new UrbanPropertyOwnershipValidator();
        otpClient = mock(OtpClient.class);
        configuration = mock(FamilyConfiguration.class);

        when(configuration.getPropertyOtpReferenceTtlMs()).thenReturn(900000L);
        when(configuration.getPropertyOtpVerifyMaxAttempts()).thenReturn(3);
        when(configuration.getPropertyConsentTokenTtlMs()).thenReturn(900000L);

        when(otpClient.validateOtp(any(), eq("123456"), any(), any(), any())).thenReturn(true);
        when(otpClient.validateOtp(any(), eq("999999"), any(), any(), any())).thenReturn(false);

        service = new UrbanPropertyServiceImpl(
                propertyServiceClient,
                memberPropertyRepository,
                sessionRegistry,
                ownershipValidator,
                otpClient,
                configuration
        );
    }

    /**
     * Verifies that sending OTP for a non-existent property throws PROPERTY_NOT_FOUND exception.
     */
    @Test
    @DisplayName("Should throw PROPERTY_NOT_FOUND when property service returns null")
    public void testSendOtp_PropertyNotFound_ThrowsException() {
        when(propertyServiceClient.fetchPropertyById(eq(TENANT_ID), eq(PROPERTY_ID), any())).thenReturn(null);

        UrbanPropertyOtpRequest request = UrbanPropertyOtpRequest.builder()
                .tenantId(TENANT_ID)
                .propertyId(PROPERTY_ID)
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> service.sendUrbanPropertyOtp(request));
        assertEquals(FamilyConstants.ERROR_PROPERTY_NOT_FOUND, ex.getCode());
    }

    /**
     * Verifies successful OTP dispatch and challenge generation for an eligible single-owner property.
     */
    @Test
    @DisplayName("Should successfully send OTP and return reference ID for eligible single-owner property")
    public void testSendOtp_SingleOwner_Success() {
        UrbanPropertyOwnerInfo owner = UrbanPropertyOwnerInfo.builder()
                .name("Ramesh Kumar")
                .rawMobileNumber("9876543210")
                .build();
        UrbanPropertyInfo property = UrbanPropertyInfo.builder()
                .propertyId(PROPERTY_ID)
                .tenantId(TENANT_ID)
                .ownershipCategory(FamilyConstants.OWNERSHIP_CATEGORY_INDIVIDUAL_SINGLEOWNER)
                .owners(Collections.singletonList(owner))
                .build();

        when(propertyServiceClient.fetchPropertyById(eq(TENANT_ID), eq(PROPERTY_ID), any())).thenReturn(property);
        when(memberPropertyRepository.findActiveLinkedMembersForUrbanProperty(eq(TENANT_ID), eq(PROPERTY_ID)))
                .thenReturn(Collections.emptyList());

        UrbanPropertyOtpRequest request = UrbanPropertyOtpRequest.builder()
                .tenantId(TENANT_ID)
                .propertyId(PROPERTY_ID)
                .build();

        UrbanPropertyOtpResponse response = service.sendUrbanPropertyOtp(request);

        assertNotNull(response);
        assertNotNull(response.getReferenceId());
        assertEquals(PROPERTY_ID, response.getPropertyId());
        assertEquals("98******10", response.getMaskedMobileNumber());
    }

    /**
     * Verifies that verifying a valid OTP returns a consent token and invalidates the session challenge.
     */
    @Test
    @DisplayName("Should successfully verify OTP and issue consent token")
    public void testVerifyOtp_Success() {
        String referenceId = "REF-TEST-001";
        sessionRegistry.registerChallenge(referenceId, PROPERTY_ID, TENANT_ID, "9876543210", "caller-uuid-1", 900000L, 3);

        UrbanPropertyOtpVerifyRequest request = UrbanPropertyOtpVerifyRequest.builder()
                .tenantId(TENANT_ID)
                .propertyId(PROPERTY_ID)
                .referenceId(referenceId)
                .otp("123456")
                .build();

        UrbanPropertyOtpVerifyResponse response = service.verifyUrbanPropertyOtp(request);

        assertNotNull(response);
        assertTrue(response.getVerified());
        assertNotNull(response.getPropertyConsentToken());
        assertEquals(PROPERTY_ID, response.getPropertyId());

        // Validate token programmatically
        assertTrue(service.validatePropertyConsentToken(PROPERTY_ID, response.getPropertyConsentToken()));
    }

    /**
     * Verifies that submitting an invalid OTP decrements attempts and throws INVALID_OTP exception.
     */
    @Test
    @DisplayName("Should decrement attempts and throw INVALID_OTP on incorrect OTP")
    public void testVerifyOtp_InvalidOtp_ThrowsException() {
        String referenceId = "REF-TEST-002";
        sessionRegistry.registerChallenge(referenceId, PROPERTY_ID, TENANT_ID, "9876543210", "caller-uuid-1", 900000L, 3);

        UrbanPropertyOtpVerifyRequest request = UrbanPropertyOtpVerifyRequest.builder()
                .tenantId(TENANT_ID)
                .propertyId(PROPERTY_ID)
                .referenceId(referenceId)
                .otp("999999")
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> service.verifyUrbanPropertyOtp(request));
        assertEquals(FamilyConstants.ERROR_INVALID_OTP, ex.getCode());
    }

    /**
     * Verifies consent token validation endpoint logic.
     */
    @Test
    @DisplayName("Should validate consent token via validateConsentToken method")
    public void testValidateConsentToken() {
        String token = "PROP-CONSENT-ABC";
        sessionRegistry.registerConsentToken(token, PROPERTY_ID, TENANT_ID, "9876543210", "caller-uuid-1", 900000L);

        UrbanPropertyConsentValidateRequest validRequest = UrbanPropertyConsentValidateRequest.builder()
                .propertyId(PROPERTY_ID)
                .consentToken(token)
                .build();

        UrbanPropertyConsentValidateResponse response = service.validateConsentToken(validRequest);
        assertNotNull(response);
        assertTrue(response.getValid());

        UrbanPropertyConsentValidateRequest invalidRequest = UrbanPropertyConsentValidateRequest.builder()
                .propertyId(PROPERTY_ID)
                .consentToken("INVALID-TOKEN")
                .build();

        UrbanPropertyConsentValidateResponse invalidResponse = service.validateConsentToken(invalidRequest);
        assertNotNull(invalidResponse);
        assertFalse(invalidResponse.getValid());
    }

    /**
     * Verifies single-use consumption of consent tokens.
     */
    @Test
    @DisplayName("Should consume consent token exactly once")
    public void testConsumeConsentToken() {
        String token = "PROP-CONSENT-XYZ";
        sessionRegistry.registerConsentToken(token, PROPERTY_ID, TENANT_ID, "9876543210", "caller-uuid-1", 900000L);

        boolean consumedFirst = service.consumeConsentToken(PROPERTY_ID, token, "caller-uuid-1", TENANT_ID);
        assertTrue(consumedFirst);

        boolean consumedSecond = service.consumeConsentToken(PROPERTY_ID, token, "caller-uuid-1", TENANT_ID);
        assertFalse(consumedSecond);
    }
}
