package org.upyog.family.domain.service.property;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;
import org.egov.tracer.model.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.domain.validator.RuralPropertyValidator;
import org.upyog.family.persistence.repository.FamilyRepository;
import org.upyog.family.persistence.repository.MemberPropertyRepository;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.KafkaProducer;
import org.upyog.family.web.contract.AuditDetails;
import org.upyog.family.web.contract.Family;
import org.upyog.family.web.contract.FamilyDocument;
import org.upyog.family.web.contract.FamilyMember;
import org.upyog.family.web.contract.FamilyRequest;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.PropertyOwner;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Service implementation managing standalone CRUD operations and lifecycle status mutations for citizen rural properties
 * within family aggregates in UPYOG.
 *
 * <p>Persists entity mutations asynchronously through eGov Persister via Kafka topics, strictly adhering to
 * platform non-blocking architecture.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class RuralPropertyServiceImpl implements RuralPropertyService {

    private final MemberPropertyRepository propertyRepository;
    private final FamilyRepository familyRepository;
    private final KafkaProducer kafkaProducer;
    private final FamilyConfiguration configuration;
    private final RuralPropertyValidator ruralPropertyValidator;

    /**
     * Constructs {@link RuralPropertyServiceImpl} with required collaborators and domain validator.
     *
     * @param propertyRepository     persistence repository for property queries
     * @param familyRepository       repository for retrieving family aggregates
     * @param kafkaProducer          Kafka message producer for persister dispatches
     * @param configuration          service configuration properties
     * @param ruralPropertyValidator validator enforcing rural property domain rules
     */
    @Autowired
    public RuralPropertyServiceImpl(MemberPropertyRepository propertyRepository,
                                    FamilyRepository familyRepository,
                                    KafkaProducer kafkaProducer,
                                    FamilyConfiguration configuration,
                                    RuralPropertyValidator ruralPropertyValidator) {
        this.propertyRepository = Objects.requireNonNull(propertyRepository, "MemberPropertyRepository is required");
        this.familyRepository = Objects.requireNonNull(familyRepository, "FamilyRepository is required");
        this.kafkaProducer = Objects.requireNonNull(kafkaProducer, "KafkaProducer is required");
        this.configuration = Objects.requireNonNull(configuration, "FamilyConfiguration is required");
        this.ruralPropertyValidator = Objects.requireNonNull(ruralPropertyValidator, "RuralPropertyValidator is required");
    }

    /**
     * Backward-compatible constructor without validator.
     *
     * @param propertyRepository persistence repository for property queries
     * @param familyRepository   repository for retrieving family aggregates
     * @param kafkaProducer      Kafka message producer for persister dispatches
     * @param configuration      service configuration properties
     */
    public RuralPropertyServiceImpl(MemberPropertyRepository propertyRepository,
                                    FamilyRepository familyRepository,
                                    KafkaProducer kafkaProducer,
                                    FamilyConfiguration configuration) {
        this(propertyRepository, familyRepository, kafkaProducer, configuration, new RuralPropertyValidator());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MemberProperty createRuralProperty(RuralPropertyRequest request) {
        ruralPropertyValidator.validateCreate(request);

        RequestInfo requestInfo = request.getRequestInfo();
        MemberProperty prop = request.resolveProperty();
        String tenantId = prop.getTenantId();
        String userUuid = request.resolveUserUuid();
        RuralPropertyDetail rural = prop.getRuralPropertyDetail();

        String callerUuid = resolveCallerUuid(requestInfo);
        long now = System.currentTimeMillis();

        AuditDetails auditDetails = AuditDetails.builder()
                .createdBy(callerUuid)
                .createdTime(now)
                .lastModifiedBy(callerUuid)
                .lastModifiedTime(now)
                .build();

        Family family = resolveFamilyForProperty(request, userUuid, tenantId);
        FamilyMember member = resolveMemberInFamily(family, userUuid, request.getMemberId());

        if (StringUtils.isBlank(prop.getId())) {
            prop.setId(UUID.randomUUID().toString());
        }
        prop.setFamilyId(family.getFamilyId());
        prop.setMemberId(member.getMemberId());
        prop.setUserUuid(member.getUserUuid());
        prop.setTenantId(family.getTenantId());
        prop.setLocalityType(FamilyConstants.LOCALITY_TYPE_RURAL);
        if (StringUtils.isBlank(prop.getStatus())) {
            prop.setStatus(FamilyConstants.STATUS_ACTIVE);
        }
        prop.setAuditDetails(auditDetails);

        rural.setPropertyId(prop.getId());
        rural.setTenantId(family.getTenantId());
        rural.setAuditDetails(auditDetails);

        if (prop.getOwners() != null) {
            for (PropertyOwner owner : prop.getOwners()) {
                if (StringUtils.isBlank(owner.getId())) {
                    owner.setId(UUID.randomUUID().toString());
                }
                owner.setPropertyId(prop.getId());
                owner.setTenantId(family.getTenantId());
                if (owner.getActive() == null) {
                    owner.setActive(true);
                }
                owner.setAuditDetails(auditDetails);
            }
        }

        if (member.getProperties() == null) {
            member.setProperties(new ArrayList<>());
        }
        member.getProperties().add(prop);

        // Register document in family documents if present
        if (prop.getDocument() != null) {
            FamilyDocument doc = prop.getDocument();
            if (StringUtils.isBlank(doc.getId())) {
                doc.setId(UUID.randomUUID().toString());
            }
            doc.setFamilyId(family.getFamilyId());
            doc.setMemberId(member.getMemberId());
            doc.setUserUuid(member.getUserUuid());
            doc.setTenantId(family.getTenantId());
            doc.setReferenceType(FamilyConstants.REFERENCE_TYPE_PROPERTY);
            doc.setReferenceId(prop.getId());
            doc.setAuditDetails(auditDetails);

            if (family.getDocuments() == null) {
                family.setDocuments(new ArrayList<>());
            }
            if (family.getDocuments().stream().noneMatch(d -> doc.getId().equals(d.getId()))) {
                family.getDocuments().add(doc);
            }
        }

        family.getAuditDetails().setLastModifiedBy(callerUuid);
        family.getAuditDetails().setLastModifiedTime(now);

        // Dispatch asynchronous persistence via Kafka Persister
        kafkaProducer.push(configuration.getUpdateFamilyTopic(), new FamilyRequest(requestInfo, family));
        log.info("[RURAL-PROP-SERVICE] Queued rural property {} creation to Kafka persister for family {}",
                prop.getId(), family.getFamilyId());

        return prop;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MemberProperty updateRuralProperty(RuralPropertyRequest request) {
        ruralPropertyValidator.validateUpdate(request);

        RequestInfo requestInfo = request.getRequestInfo();
        MemberProperty prop = request.resolveProperty();
        String tenantId = prop.getTenantId();
        String userUuid = request.resolveUserUuid();
        Family family = resolveFamilyForProperty(request, userUuid, tenantId);

        MemberProperty existingProp = null;
        FamilyMember targetMember = null;
        if (family.getMembers() != null) {
            for (FamilyMember m : family.getMembers()) {
                if (m.getProperties() != null) {
                    for (MemberProperty p : m.getProperties()) {
                        if (prop.getId().equals(p.getId())) {
                            existingProp = p;
                            targetMember = m;
                            break;
                        }
                    }
                }
                if (existingProp != null) break;
            }
        }

        if (existingProp == null) {
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_NOT_FOUND,
                    FamilyConstants.MSG_RURAL_PROPERTY_NOT_FOUND_IN_FAMILY_PREFIX + prop.getId() + FamilyConstants.MSG_RURAL_PROPERTY_NOT_FOUND_IN_FAMILY_MIDDLE + family.getFamilyId());
        }

        String callerUuid = resolveCallerUuid(requestInfo);
        long now = System.currentTimeMillis();

        if (StringUtils.isNotBlank(prop.getOwnershipType())) {
            existingProp.setOwnershipType(prop.getOwnershipType());
        }
        if (prop.getDeclarationConfirmed() != null) {
            existingProp.setDeclarationConfirmed(prop.getDeclarationConfirmed());
        }
        if (StringUtils.isNotBlank(prop.getStatus())) {
            existingProp.setStatus(prop.getStatus());
        }

        if (prop.getRuralPropertyDetail() != null) {
            RuralPropertyDetail updateDetail = prop.getRuralPropertyDetail();
            RuralPropertyDetail existingDetail = existingProp.getRuralPropertyDetail();
            if (existingDetail == null) {
                existingDetail = updateDetail;
                existingDetail.setPropertyId(existingProp.getId());
                existingDetail.setTenantId(family.getTenantId());
                existingProp.setRuralPropertyDetail(existingDetail);
            } else {
                if (StringUtils.isNotBlank(updateDetail.getGramPanchayat())) existingDetail.setGramPanchayat(updateDetail.getGramPanchayat());
                if (StringUtils.isNotBlank(updateDetail.getVillageName())) existingDetail.setVillageName(updateDetail.getVillageName());
                if (StringUtils.isNotBlank(updateDetail.getWardNumber())) existingDetail.setWardNumber(updateDetail.getWardNumber());
                if (StringUtils.isNotBlank(updateDetail.getPropertyAddress())) existingDetail.setPropertyAddress(updateDetail.getPropertyAddress());
                if (StringUtils.isNotBlank(updateDetail.getPropertyType())) existingDetail.setPropertyType(updateDetail.getPropertyType());
                if (StringUtils.isNotBlank(updateDetail.getPropertyUsage())) existingDetail.setPropertyUsage(updateDetail.getPropertyUsage());
                if (StringUtils.isNotBlank(updateDetail.getSurveyNumber())) existingDetail.setSurveyNumber(updateDetail.getSurveyNumber());
            }
            if (existingDetail.getAuditDetails() == null) {
                existingDetail.setAuditDetails(AuditDetails.builder().createdBy(callerUuid).createdTime(now).build());
            }
            existingDetail.getAuditDetails().setLastModifiedBy(callerUuid);
            existingDetail.getAuditDetails().setLastModifiedTime(now);
        }

        if (existingProp.getAuditDetails() == null) {
            existingProp.setAuditDetails(AuditDetails.builder().createdBy(callerUuid).createdTime(now).build());
        }
        existingProp.getAuditDetails().setLastModifiedBy(callerUuid);
        existingProp.getAuditDetails().setLastModifiedTime(now);

        family.getAuditDetails().setLastModifiedBy(callerUuid);
        family.getAuditDetails().setLastModifiedTime(now);

        kafkaProducer.push(configuration.getUpdateFamilyTopic(), new FamilyRequest(requestInfo, family));
        log.info("[RURAL-PROP-SERVICE] Queued rural property {} update to Kafka persister for family {}",
                existingProp.getId(), family.getFamilyId());

        return existingProp;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MemberProperty> searchRuralProperties(RuralPropertySearchCriteria criteria, RequestInfo requestInfo) {
        ruralPropertyValidator.validateSearch(criteria);
        return propertyRepository.searchRuralProperties(criteria);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MemberProperty deleteRuralProperty(RuralPropertyRequest request) {
        ruralPropertyValidator.validateDelete(request);
        MemberProperty prop = request.resolveProperty();
        return deactivateRuralProperty(prop.getId(), prop.getTenantId(), request.getRequestInfo());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public MemberProperty deactivateRuralProperty(String propertyId, String tenantId, RequestInfo requestInfo) {
        if (StringUtils.isBlank(propertyId) || StringUtils.isBlank(tenantId)) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PARAMETERS, FamilyConstants.MSG_PROPERTY_ID_TENANT_ID_MANDATORY);
        }

        Optional<MemberProperty> opt = propertyRepository.findPropertyById(propertyId, tenantId);
        if (opt.isEmpty()) {
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_NOT_FOUND, FamilyConstants.MSG_NO_MUNICIPAL_PROPERTY_FOUND_PREFIX + propertyId);
        }

        MemberProperty prop = opt.get();
        String familyId = prop.getFamilyId();
        if (StringUtils.isBlank(familyId)) {
            throw new CustomException(FamilyConstants.ERROR_FAMILY_ID_MISSING, FamilyConstants.MSG_FAMILY_ID_MISSING_PROPERTY);
        }

        Family family = familyRepository.findByFamilyIdAndTenantId(familyId, tenantId).orElseThrow(() ->
                new CustomException(FamilyConstants.ERROR_FAMILY_NOT_FOUND, FamilyConstants.MSG_FAMILY_NOT_FOUND_WITH_ID_PREFIX + familyId));

        String callerUuid = resolveCallerUuid(requestInfo);
        long now = System.currentTimeMillis();

        prop.setStatus(FamilyConstants.STATUS_INACTIVE);
        if (prop.getAuditDetails() == null) {
            prop.setAuditDetails(AuditDetails.builder().createdBy(callerUuid).createdTime(now).build());
        }
        prop.getAuditDetails().setLastModifiedBy(callerUuid);
        prop.getAuditDetails().setLastModifiedTime(now);

        // Update in family member list
        if (family.getMembers() != null) {
            for (FamilyMember m : family.getMembers()) {
                if (m.getProperties() != null) {
                    for (MemberProperty p : m.getProperties()) {
                        if (propertyId.equals(p.getId())) {
                            p.setStatus(FamilyConstants.STATUS_INACTIVE);
                            p.setAuditDetails(prop.getAuditDetails());
                        }
                    }
                }
            }
        }

        family.getAuditDetails().setLastModifiedBy(callerUuid);
        family.getAuditDetails().setLastModifiedTime(now);

        kafkaProducer.push(configuration.getUpdateFamilyTopic(), new FamilyRequest(requestInfo, family));
        log.info("[RURAL-PROP-SERVICE] Queued rural property {} deactivation to Kafka persister for family {}",
                propertyId, familyId);

        return prop;
    }

    /**
     * Resolves the parent {@link Family} entity from request parameters or citizen user UUID.
     *
     * @param request  the rural property request
     * @param userUuid citizen user UUID
     * @param tenantId tenant identifier
     * @return non-null {@link Family} aggregate
     * @throws CustomException if family cannot be located
     */
    private Family resolveFamilyForProperty(RuralPropertyRequest request, String userUuid, String tenantId) {
        String familyId = request.getFamilyId();
        if (StringUtils.isNotBlank(familyId)) {
            return familyRepository.findByFamilyIdAndTenantId(familyId, tenantId).orElseThrow(() ->
                    new CustomException(FamilyConstants.ERROR_FAMILY_NOT_FOUND, FamilyConstants.MSG_FAMILY_NOT_FOUND_WITH_ID_PREFIX + familyId));
        }

        if (StringUtils.isNotBlank(userUuid)) {
            List<String> activeFamilyIds = familyRepository.findActiveFamilyIdsByMemberUuid(userUuid);
            if (activeFamilyIds != null && !activeFamilyIds.isEmpty()) {
                String resolvedFamId = activeFamilyIds.get(0);
                return familyRepository.findByFamilyIdAndTenantId(resolvedFamId, tenantId).orElseThrow(() ->
                        new CustomException(FamilyConstants.ERROR_FAMILY_NOT_FOUND, FamilyConstants.MSG_FAMILY_NOT_FOUND_WITH_ID_PREFIX + resolvedFamId));
            }
        }

        throw new CustomException(FamilyConstants.ERROR_FAMILY_RESOLUTION_FAILED,
                FamilyConstants.MSG_FAMILY_RESOLUTION_FAILED_PREFIX + userUuid + FamilyConstants.MSG_FAMILY_RESOLUTION_FAILED_SUFFIX);
    }

    /**
     * Resolves target {@link FamilyMember} within the family aggregate.
     *
     * @param family   parent family aggregate
     * @param userUuid citizen user UUID
     * @param memberId business member identifier
     * @return non-null {@link FamilyMember}
     * @throws CustomException if member is not found
     */
    private FamilyMember resolveMemberInFamily(Family family, String userUuid, String memberId) {
        if (family.getMembers() == null || family.getMembers().isEmpty()) {
            throw new CustomException(FamilyConstants.ERROR_NO_MEMBERS_FOUND, FamilyConstants.MSG_NO_MEMBERS_FOUND);
        }

        if (StringUtils.isBlank(memberId) && StringUtils.isBlank(userUuid)) {
            throw new CustomException(FamilyConstants.ERROR_MEMBER_IDENTIFIER_MANDATORY, FamilyConstants.MSG_MEMBER_IDENTIFIER_MANDATORY);
        }

        for (FamilyMember m : family.getMembers()) {
            if (StringUtils.isNotBlank(memberId) && memberId.equals(m.getMemberId())) {
                return m;
            }
            if (StringUtils.isNotBlank(userUuid) && userUuid.equals(m.getUserUuid())) {
                return m;
            }
        }

        throw new CustomException(FamilyConstants.ERROR_MEMBER_NOT_FOUND, FamilyConstants.MSG_MEMBER_NOT_FOUND_MATCHING_PREFIX + family.getFamilyId());
    }

    /**
     * Resolves the authenticated caller user UUID from {@link RequestInfo}.
     * Throws an exception if user info or caller UUID is missing, complying with zero-fallback security policy.
     *
     * @param requestInfo the request metadata containing user authentication context
     * @return non-blank caller user UUID string
     * @throws CustomException if requestInfo, userInfo, or caller UUID is missing or blank
     */
    private String resolveCallerUuid(RequestInfo requestInfo) {
        if (requestInfo == null || requestInfo.getUserInfo() == null || StringUtils.isBlank(requestInfo.getUserInfo().getUuid())) {
            throw new CustomException(FamilyConstants.ERROR_CALLER_AUTHENTICATION_REQUIRED, FamilyConstants.MSG_CALLER_AUTHENTICATION_REQUIRED);
        }
        return requestInfo.getUserInfo().getUuid().trim();
    }
}
