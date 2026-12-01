package org.upyog.family.persistence.repository;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.upyog.family.persistence.builder.MemberPropertyQueryBuilder;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC-backed implementation of {@link MemberPropertyRepository} querying property assets
 * in {@code ug_family_member_property} and related tables.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Repository
@Slf4j
public class MemberPropertyRepositoryImpl implements MemberPropertyRepository {

    private final JdbcTemplate jdbcTemplate;
    private final MemberPropertyQueryBuilder queryBuilder;

    /**
     * Constructs a {@link MemberPropertyRepositoryImpl} with required JDBC template and query builder.
     *
     * @param jdbcTemplate Spring JdbcTemplate for database query execution
     * @param queryBuilder dynamic SQL query builder for property queries
     */
    @Autowired
    public MemberPropertyRepositoryImpl(JdbcTemplate jdbcTemplate, MemberPropertyQueryBuilder queryBuilder) {
        this.jdbcTemplate = jdbcTemplate;
        this.queryBuilder = queryBuilder;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Map<String, Object>> findActiveLinkedMembersForUrbanProperty(String tenantId, String upyogPropertyId) {
        if (StringUtils.isBlank(tenantId) || StringUtils.isBlank(upyogPropertyId)) {
            return new ArrayList<>();
        }
        return jdbcTemplate.queryForList(MemberPropertyQueryBuilder.SELECT_ACTIVE_LINKED_USERS_SQL,
                tenantId.trim(), upyogPropertyId.trim());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MemberProperty> searchRuralProperties(RuralPropertySearchCriteria criteria) {
        List<Object> preparedStmtList = new ArrayList<>();
        String sql = queryBuilder.getRuralPropertySearchQuery(criteria, preparedStmtList);
        log.debug("[MEMBER-PROP-REPO] Executing rural property search SQL: {} with params: {}", sql, preparedStmtList);
        return jdbcTemplate.query(sql, preparedStmtList.toArray(), (rs, rowNum) -> {
            RuralPropertyDetail rural = null;
            if (StringUtils.isNotBlank(rs.getString("r_gram_panchayat"))) {
                rural = RuralPropertyDetail.builder()
                        .propertyId(rs.getString("p_id"))
                        .tenantId(rs.getString("p_tenant_id"))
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
                    .ruralPropertyDetail(rural)
                    .status(rs.getString("p_status"))
                    .build();
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<MemberProperty> findPropertyById(String propertyRecordId, String tenantId) {
        if (StringUtils.isBlank(propertyRecordId) || StringUtils.isBlank(tenantId)) {
            return Optional.empty();
        }
        RuralPropertySearchCriteria criteria = RuralPropertySearchCriteria.builder()
                .id(propertyRecordId)
                .tenantId(tenantId)
                .limit(1)
                .offset(0)
                .build();
        List<MemberProperty> list = searchRuralProperties(criteria);
        return (list != null && !list.isEmpty()) ? Optional.of(list.get(0)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String findRuralPropertyId(String userUuid, String surveyNumber) {
        if (StringUtils.isBlank(userUuid) || StringUtils.isBlank(surveyNumber)) {
            return null;
        }
        String sql = "SELECT p.id FROM ug_family_member_property p " +
                "JOIN ug_family_member_rural_property r ON p.id = r.property_record_id " +
                "WHERE p.user_uuid = ? AND r.survey_number = ? AND p.status = '" + FamilyConstants.STATUS_ACTIVE + "' LIMIT 1";
        List<String> list = jdbcTemplate.queryForList(sql, String.class, userUuid.trim(), surveyNumber.trim());
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String findRuralPropertyIdByPropertyId(String userUuid, String propertyId) {
        if (StringUtils.isBlank(userUuid) || StringUtils.isBlank(propertyId)) {
            return null;
        }
        String sql = "SELECT p.id FROM ug_family_member_property p " +
                "WHERE p.user_uuid = ? AND p.id = ? AND p.status = '" + FamilyConstants.STATUS_ACTIVE + "' LIMIT 1";
        List<String> list = jdbcTemplate.queryForList(sql, String.class, userUuid.trim(), propertyId.trim());
        return list.isEmpty() ? null : list.get(0);
    }
}
