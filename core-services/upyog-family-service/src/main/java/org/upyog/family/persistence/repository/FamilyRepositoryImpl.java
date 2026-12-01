package org.upyog.family.persistence.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.upyog.family.domain.model.LineageActionType;
import org.upyog.family.persistence.builder.FamilyQueryBuilder;
import org.upyog.family.persistence.rowmapper.FamilyRowMapper;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.FamilyJsonConverter;
import org.upyog.family.web.contract.Family;
import org.upyog.family.web.contract.FamilyDocument;
import org.upyog.family.web.contract.FamilyLineage;
import org.upyog.family.web.contract.FamilyMember;
import org.upyog.family.web.contract.FamilySearchCriteria;
import org.upyog.family.web.contract.MemberIncome;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.MemberVehicle;
import org.upyog.family.web.contract.PropertyOwner;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.UrbanPropertyDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * JDBC-backed repository implementation persisting family entities to ug_ tables in UPYOG.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Repository
@Slf4j
public class FamilyRepositoryImpl implements FamilyRepository {

    private final JdbcTemplate jdbcTemplate;
    private final FamilyQueryBuilder queryBuilder;
    private final FamilyRowMapper rowMapper;
    private final FamilyJsonConverter jsonConverter;

    /**
     * Constructs a FamilyRepositoryImpl with required database access and parsing dependencies.
     *
     * @param jdbcTemplate Spring JdbcTemplate for database query execution
     * @param queryBuilder dynamic SQL query builder for family operations
     * @param rowMapper extractor mapping relational rows into Family aggregate graphs
     * @param jsonConverter utility component for JSON serialization of JSONB columns
     */
    @Autowired
    public FamilyRepositoryImpl(JdbcTemplate jdbcTemplate,
                                FamilyQueryBuilder queryBuilder,
                                FamilyRowMapper rowMapper,
                                FamilyJsonConverter jsonConverter) {
        this.jdbcTemplate = jdbcTemplate;
        this.queryBuilder = queryBuilder;
        this.rowMapper = rowMapper;
        this.jsonConverter = jsonConverter != null ? jsonConverter : new FamilyJsonConverter(new ObjectMapper());
    }

    /**
     * Persists a new Family aggregate, associated members, and verification documents to {@code ug_family},
     * {@code ug_family_member}, and {@code ug_family_document} relational tables.
     *
     * <p>Binds all household attributes including {@code application_status}, {@code application_no},
     * {@code approved_by}, {@code approval_date}, {@code family_certificate_id}, and creates an immutable snapshot
     * in {@code ug_family_audit}.</p>
     *
     * @param family the Family aggregate to persist
     * @return the persisted Family aggregate
     */
    @Override
    @Transactional
    public Family save(Family family) {
        log.info("[UPYOG-FAMILY-REPO] Saving new family: familyId={}, tenant={}", family.getFamilyId(), family.getTenantId());

        if (StringUtils.isBlank(family.getId())) {
            family.setId(UUID.randomUUID().toString());
        }

        String additionalDetailsJson = convertToJsonString(family.getAdditionalDetails());
        String familyType = StringUtils.isNotBlank(family.getFamilyType())
                ? family.getFamilyType()
                : FamilyConstants.TYPE_UPYOG_INTERNAL;

        jdbcTemplate.update(FamilyQueryBuilder.INSERT_FAMILY_SQL,
                family.getId(),
                family.getFamilyId(),
                family.getTenantId(),
                family.getHeadUserUuid(),
                family.getCategory(),
                family.getStatus() != null ? family.getStatus().name() : FamilyConstants.STATUS_ACTIVE,
                familyType,
                additionalDetailsJson,
                family.getAuditDetails() != null ? family.getAuditDetails().getCreatedBy() : null,
                family.getAuditDetails() != null ? family.getAuditDetails().getCreatedTime() : null,
                family.getAuditDetails() != null ? family.getAuditDetails().getLastModifiedBy() : null,
                family.getAuditDetails() != null ? family.getAuditDetails().getLastModifiedTime() : null
        );

        jdbcTemplate.update(FamilyQueryBuilder.INSERT_FAMILY_AUDIT_SQL, family.getFamilyId());

        if (family.getMembers() != null) {
            for (FamilyMember member : family.getMembers()) {
                if (StringUtils.isBlank(member.getId())) {
                    member.setId(UUID.randomUUID().toString());
                }
                member.setFamilyId(family.getFamilyId());
                member.setTenantId(family.getTenantId());

                String memberDetailsJson = convertToJsonString(member.getAdditionalDetails());

                jdbcTemplate.update(FamilyQueryBuilder.INSERT_MEMBER_SQL,
                        member.getId(),
                        member.getMemberId(),
                        member.getFamilyId(),
                        member.getTenantId(),
                        member.getUserUuid(),
                        member.getRelationshipWithHead(),
                        Boolean.TRUE.equals(member.getIsHead()),
                        Boolean.TRUE.equals(member.getIsVerified()),
                        Boolean.TRUE.equals(member.getIsApproved()),
                        member.getActive() != null ? member.getActive() : Boolean.TRUE,
                        member.getStatus() != null ? member.getStatus().name() : (Boolean.FALSE.equals(member.getActive()) ? FamilyConstants.STATUS_EXITED : FamilyConstants.STATUS_ACTIVE),
                        member.getExitReason() != null ? member.getExitReason().name() : null,
                        member.getExitDate(),
                        member.getConsentToken(),
                        member.getConsentDate(),
                        member.getEffectiveFrom(),
                        member.getEffectiveTo(),
                        memberDetailsJson,
                        member.getAuditDetails() != null ? member.getAuditDetails().getCreatedBy() : null,
                        member.getAuditDetails() != null ? member.getAuditDetails().getCreatedTime() : null,
                        member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedBy() : null,
                        member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedTime() : null
                );
            }
        }

        return family;
    }

    /**
     * Updates an existing Family aggregate and synchronizes members and document records in UPYOG.
     *
     * @param family the updated Family aggregate
     * @return the updated Family aggregate
     */
    @Override
    @Transactional
    public Family update(Family family) {
        log.info("[UPYOG-FAMILY-REPO] Updating family: familyId={}, status={}", family.getFamilyId(), family.getStatus());

        String additionalDetailsJson = convertToJsonString(family.getAdditionalDetails());
        String familyType = StringUtils.isNotBlank(family.getFamilyType())
                ? family.getFamilyType()
                : FamilyConstants.TYPE_UPYOG_INTERNAL;

        jdbcTemplate.update(FamilyQueryBuilder.UPDATE_FAMILY_SQL,
                family.getHeadUserUuid(),
                family.getCategory(),
                family.getStatus() != null ? family.getStatus().name() : FamilyConstants.STATUS_ACTIVE,
                familyType,
                additionalDetailsJson,
                family.getAuditDetails() != null ? family.getAuditDetails().getLastModifiedBy() : null,
                family.getAuditDetails() != null ? family.getAuditDetails().getLastModifiedTime() : null,
                family.getFamilyId()
        );

        jdbcTemplate.update(FamilyQueryBuilder.INSERT_FAMILY_AUDIT_SQL, family.getFamilyId());

        if (family.getMembers() != null) {
            for (FamilyMember member : family.getMembers()) {
                String memberDetailsJson = convertToJsonString(member.getAdditionalDetails());

                if (StringUtils.isNotBlank(member.getId()) && existsMember(member.getId())) {
                    jdbcTemplate.update(FamilyQueryBuilder.UPDATE_MEMBER_SQL,
                            member.getMemberId(),
                            member.getUserUuid(),
                            member.getRelationshipWithHead(),
                            Boolean.TRUE.equals(member.getIsHead()),
                            Boolean.TRUE.equals(member.getIsVerified()),
                            Boolean.TRUE.equals(member.getIsApproved()),
                            member.getActive() != null ? member.getActive() : Boolean.TRUE,
                            member.getStatus() != null ? member.getStatus().name() : (Boolean.FALSE.equals(member.getActive()) ? FamilyConstants.STATUS_EXITED : FamilyConstants.STATUS_ACTIVE),
                            member.getExitReason() != null ? member.getExitReason().name() : null,
                            member.getExitDate(),
                            member.getConsentToken(),
                            member.getConsentDate(),
                            member.getEffectiveFrom(),
                            member.getEffectiveTo(),
                            memberDetailsJson,
                            member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedBy() : null,
                            member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedTime() : null,
                            member.getId()
                    );
                } else {
                    if (StringUtils.isBlank(member.getId())) {
                        member.setId(UUID.randomUUID().toString());
                    }
                    member.setFamilyId(family.getFamilyId());
                    member.setTenantId(family.getTenantId());

                    jdbcTemplate.update(FamilyQueryBuilder.INSERT_MEMBER_SQL,
                            member.getId(),
                            member.getMemberId(),
                            member.getFamilyId(),
                            member.getTenantId(),
                            member.getUserUuid(),
                            member.getRelationshipWithHead(),
                            Boolean.TRUE.equals(member.getIsHead()),
                            Boolean.TRUE.equals(member.getIsVerified()),
                            Boolean.TRUE.equals(member.getIsApproved()),
                            member.getActive() != null ? member.getActive() : Boolean.TRUE,
                            member.getStatus() != null ? member.getStatus().name() : (Boolean.FALSE.equals(member.getActive()) ? FamilyConstants.STATUS_EXITED : FamilyConstants.STATUS_ACTIVE),
                            member.getExitReason() != null ? member.getExitReason().name() : null,
                            member.getExitDate(),
                            member.getConsentToken(),
                            member.getConsentDate(),
                            member.getEffectiveFrom(),
                            member.getEffectiveTo(),
                            memberDetailsJson,
                            member.getAuditDetails() != null ? member.getAuditDetails().getCreatedBy() : null,
                            member.getAuditDetails() != null ? member.getAuditDetails().getCreatedTime() : null,
                            member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedBy() : null,
                            member.getAuditDetails() != null ? member.getAuditDetails().getLastModifiedTime() : null
                    );
                }
            }
        }

        return family;
    }

    /**
     * Executes dynamic SQL query search for family units in UPYOG using JdbcTemplate and FamilyRowMapper.
     *
     * @param criteria query search filters
     * @return list of matching Family domain objects
     */
    @Override
    public List<Family> search(FamilySearchCriteria criteria) {
        List<Object> preparedStmtList = new ArrayList<>();
        String sql = queryBuilder.getFamilySearchQuery(criteria, preparedStmtList);
        log.debug("[UPYOG-FAMILY-REPO] Executing search SQL: {} with params: {}", sql, preparedStmtList);
        List<Family> families = jdbcTemplate.query(sql, preparedStmtList.toArray(), rowMapper);
        enrichFamilyAssets(families);
        return families;
    }

    /**
     * Finds a unique Family aggregate by its family identifier and tenant identifier.
     *
     * @param familyId unique family identifier
     * @param tenantId tenant identifier representing city/state hierarchy
     * @return Optional containing the Family aggregate if found, otherwise Optional.empty()
     */
    @Override
    public Optional<Family> findByFamilyIdAndTenantId(String familyId, String tenantId) {
        if (StringUtils.isBlank(familyId) || StringUtils.isBlank(tenantId)) {
            return Optional.empty();
        }
        FamilySearchCriteria criteria = FamilySearchCriteria.builder()
                .familyId(familyId)
                .tenantId(tenantId)
                .limit(1)
                .offset(0)
                .build();
        List<Family> families = search(criteria);
        return (families != null && !families.isEmpty()) ? Optional.of(families.get(0)) : Optional.empty();
    }

    /**
     * Queries active family IDs for a citizen UUID to enforce multi-family exclusivity in UPYOG.
     *
     * @param userUuid citizen user UUID
     * @return list of active family ID strings
     */
    @Override
    public List<String> findActiveFamilyIdsByMemberUuid(String userUuid) {
        List<Object> preparedStmtList = new ArrayList<>();
        String sql = queryBuilder.getActiveFamilyByMemberUuidQuery(userUuid, preparedStmtList);
        return jdbcTemplate.queryForList(sql, preparedStmtList.toArray(), String.class);
    }

    /**
     * Inserts a historical genealogy event into ug_family_lineage in UPYOG.
     *
     * @param lineage the lineage event record
     */
    @Override
    @Transactional
    public void saveLineage(FamilyLineage lineage) {
        log.info("[UPYOG-FAMILY-REPO] Persisting family lineage: parent={}, child={}, action={}",
                lineage.getParentFamilyId(), lineage.getChildFamilyId(), lineage.getActionType());

        if (StringUtils.isBlank(lineage.getId())) {
            lineage.setId(UUID.randomUUID().toString());
        }

        jdbcTemplate.update(FamilyQueryBuilder.INSERT_LINEAGE_SQL,
                lineage.getId(),
                lineage.getParentFamilyId(),
                lineage.getChildFamilyId(),
                lineage.getActionType() != null ? lineage.getActionType().name() : null,
                lineage.getReason(),
                lineage.getCreatedTime() != null ? lineage.getCreatedTime() : System.currentTimeMillis()
        );
    }

    /**
     * Retrieves lineage history for a family unit from ug_family_lineage in UPYOG.
     *
     * @param familyId unique family identifier
     * @return list of FamilyLineage events
     */
    @Override
    public List<FamilyLineage> findLineageByFamilyId(String familyId) {
        String sql = FamilyQueryBuilder.SELECT_LINEAGE_BY_FAMILY_ID_SQL;
        return jdbcTemplate.query(sql, (rs, rowNum) -> FamilyLineage.builder()
                .id(rs.getString("id"))
                .parentFamilyId(rs.getString("parent_family_id"))
                .childFamilyId(rs.getString("child_family_id"))
                .actionType(LineageActionType.fromValue(rs.getString("action_type")))
                .reason(rs.getString("reason"))
                .createdTime(rs.getLong("created_time"))
                .build(), familyId, familyId);
    }

    /**
     * Checks if a member record exists in the ug_family_member database table.
     *
     * @param memberId unique member record identifier
     * @return true if the member row exists, false otherwise
     */
    private boolean existsMember(String memberId) {
        Integer count = jdbcTemplate.queryForObject(FamilyQueryBuilder.EXISTS_MEMBER_SQL, Integer.class, memberId);
        return count != null && count > 0;
    }

    /**
     * Enriches retrieved families and members with declared properties, vehicles, and income.
     *
     * @param families list of family units
     */
    private void enrichFamilyAssets(List<Family> families) {
        if (families == null || families.isEmpty()) {
            return;
        }

        for (Family family : families) {
            if (family.getMembers() == null || family.getMembers().isEmpty()) {
                continue;
            }

            Map<String, FamilyMember> memberByMemberId = new HashMap<>();
            Map<String, FamilyMember> memberByUserUuid = new HashMap<>();
            for (FamilyMember m : family.getMembers()) {
                if (StringUtils.isNotBlank(m.getMemberId())) {
                    memberByMemberId.put(m.getMemberId(), m);
                }
                if (StringUtils.isNotBlank(m.getUserUuid())) {
                    memberByUserUuid.put(m.getUserUuid(), m);
                }
            }

            // 1. Fetch and attach Properties
            try {
                List<MemberProperty> properties = jdbcTemplate.query(
                        FamilyQueryBuilder.SELECT_PROPERTIES_BY_FAMILY_ID_SQL,
                        (rs, rowNum) -> {
                            UrbanPropertyDetail urban = null;
                            if (StringUtils.isNotBlank(rs.getString("u_upyog_property_id"))) {
                                urban = UrbanPropertyDetail.builder()
                                        .propertyId(rs.getString("p_id"))
                                        .upyogPropertyId(rs.getString("u_upyog_property_id"))
                                        .propertyTaxAmount(rs.getBigDecimal("u_property_tax_amount"))
                                        .urbanAddress(rs.getString("u_urban_address"))
                                        .build();
                            }

                            RuralPropertyDetail rural = null;
                            if (StringUtils.isNotBlank(rs.getString("r_gram_panchayat"))) {
                                rural = RuralPropertyDetail.builder()
                                        .propertyId(rs.getString("p_id"))
                                        .gramPanchayat(rs.getString("r_gram_panchayat"))
                                        .villageName(rs.getString("r_village_name"))
                                        .wardNumber(rs.getString("r_ward_number"))
                                        .propertyAddress(rs.getString("r_property_address"))
                                        .propertyType(rs.getString("r_property_type"))
                                        .propertyUsage(rs.getString("r_property_usage"))
                                        .surveyNumber(rs.getString("r_survey_number"))
                                        .build();
                            }

                            return MemberProperty.builder()
                                    .id(rs.getString("p_id"))
                                    .familyId(rs.getString("p_family_id"))
                                    .memberId(rs.getString("p_member_id"))
                                    .userUuid(rs.getString("p_user_uuid"))
                                    .tenantId(rs.getString("p_tenant_id"))
                                    .localityType(rs.getString("p_locality_type"))
                                    .ownershipType(rs.getString("p_ownership_type"))
                                    .declarationConfirmed(rs.getBoolean("p_declaration_confirmed"))
                                    .isVerified(rs.getBoolean("p_is_verified"))
                                    .verificationSource(rs.getString("p_verification_source"))
                                    .verificationDate(rs.getObject("p_verification_date") != null ? rs.getLong("p_verification_date") : null)
                                    .urbanPropertyDetail(urban)
                                    .ruralPropertyDetail(rural)
                                    .owners(new ArrayList<>())
                                    .status(rs.getString("p_status"))
                                    .build();
                        },
                        family.getFamilyId()
                );

                for (MemberProperty prop : properties) {
                    // Fetch owners
                    List<PropertyOwner> owners = jdbcTemplate.query(
                            FamilyQueryBuilder.SELECT_PROPERTY_OWNERS_BY_PROPERTY_ID_SQL,
                            (rs, rowNum) -> PropertyOwner.builder()
                                    .id(rs.getString("id"))
                                    .propertyId(rs.getString("property_id"))
                                    .tenantId(rs.getString("tenant_id"))
                                    .ownerType(rs.getString("owner_type"))
                                    .userUuid(rs.getString("user_uuid"))
                                    .active(rs.getBoolean("active"))
                                    .build(),
                            prop.getId()
                    );
                    prop.setOwners(owners);

                    // Attach property to matching member
                    FamilyMember targetMember = null;
                    if (StringUtils.isNotBlank(prop.getMemberId())) {
                        targetMember = memberByMemberId.get(prop.getMemberId());
                    }
                    if (targetMember == null && StringUtils.isNotBlank(prop.getUserUuid())) {
                        targetMember = memberByUserUuid.get(prop.getUserUuid());
                    }
                    if (targetMember != null) {
                        if (targetMember.getProperties() == null) {
                            targetMember.setProperties(new ArrayList<>());
                        }
                        targetMember.getProperties().add(prop);
                    }
                }
            } catch (Exception e) {
                log.warn("[UPYOG-FAMILY-REPO] Failed to enrich properties for family {}: {}", family.getFamilyId(), e.getMessage());
            }

            // 2. Fetch and attach Income
            try {
                List<MemberIncome> incomes = jdbcTemplate.query(
                        FamilyQueryBuilder.SELECT_INCOME_BY_FAMILY_ID_SQL,
                        (rs, rowNum) -> MemberIncome.builder()
                                .id(rs.getString("id"))
                                .familyId(rs.getString("family_id"))
                                .memberId(rs.getString("member_id"))
                                .userUuid(rs.getString("user_uuid"))
                                .tenantId(rs.getString("tenant_id"))
                                .occupation(rs.getString("occupation"))
                                .annualIncome(rs.getBigDecimal("annual_income"))
                                .identifierType(rs.getString("identifier_type"))
                                .identifierValue(rs.getString("identifier_value"))
                                .isVerified(rs.getBoolean("is_verified"))
                                .verificationSource(rs.getString("verification_source"))
                                .verificationDate(rs.getObject("verification_date") != null ? rs.getLong("verification_date") : null)
                                .status(rs.getString("status"))
                                .build(),
                        family.getFamilyId()
                );

                for (MemberIncome inc : incomes) {
                    FamilyMember targetMember = null;
                    if (StringUtils.isNotBlank(inc.getMemberId())) {
                        targetMember = memberByMemberId.get(inc.getMemberId());
                    }
                    if (targetMember == null && StringUtils.isNotBlank(inc.getUserUuid())) {
                        targetMember = memberByUserUuid.get(inc.getUserUuid());
                    }
                    if (targetMember != null) {
                        targetMember.setIncome(inc);
                    }
                }
            } catch (Exception e) {
                log.warn("[UPYOG-FAMILY-REPO] Failed to enrich income for family {}: {}", family.getFamilyId(), e.getMessage());
            }

            // 3. Fetch and attach Vehicles
            try {
                List<MemberVehicle> vehicles = jdbcTemplate.query(
                        FamilyQueryBuilder.SELECT_VEHICLES_BY_FAMILY_ID_SQL,
                        (rs, rowNum) -> MemberVehicle.builder()
                                .id(rs.getString("id"))
                                .familyId(rs.getString("family_id"))
                                .memberId(rs.getString("member_id"))
                                .userUuid(rs.getString("user_uuid"))
                                .tenantId(rs.getString("tenant_id"))
                                .vehicleNumber(rs.getString("vehicle_number"))
                                .purchaseDate(rs.getString("purchase_date"))
                                .isVerified(rs.getBoolean("is_verified"))
                                .verificationSource(rs.getString("verification_source"))
                                .verificationDate(rs.getObject("verification_date") != null ? rs.getLong("verification_date") : null)
                                .vehicleType(rs.getString("vehicle_type"))
                                .makerModel(rs.getString("maker_model"))
                                .fuelType(rs.getString("fuel_type"))
                                .category(rs.getString("category"))
                                .status(rs.getString("status"))
                                .build(),
                        family.getFamilyId()
                );

                for (MemberVehicle v : vehicles) {
                    FamilyMember targetMember = null;
                    if (StringUtils.isNotBlank(v.getMemberId())) {
                        targetMember = memberByMemberId.get(v.getMemberId());
                    }
                    if (targetMember == null && StringUtils.isNotBlank(v.getUserUuid())) {
                        targetMember = memberByUserUuid.get(v.getUserUuid());
                    }
                    if (targetMember != null) {
                        if (targetMember.getVehicles() == null) {
                            targetMember.setVehicles(new ArrayList<>());
                        }
                        targetMember.getVehicles().add(v);
                    }
                }
            } catch (Exception e) {
                log.warn("[UPYOG-FAMILY-REPO] Failed to enrich vehicles for family {}: {}", family.getFamilyId(), e.getMessage());
            }
        }
    }

    /**
     * Helper method to serialize an object into a JSON string using the injected jsonConverter.
     *
     * @param obj object to serialize
     * @return JSON string or null if object is null or serialization fails
     */
    private String convertToJsonString(Object obj) {
        return jsonConverter.convertToJsonString(obj);
    }
}
