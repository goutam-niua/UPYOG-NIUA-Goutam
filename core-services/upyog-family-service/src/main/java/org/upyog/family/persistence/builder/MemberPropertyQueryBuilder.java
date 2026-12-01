package org.upyog.family.persistence.builder;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.List;

/**
 * SQL Query Builder constructing dynamic queries for family member property operations in UPYOG.
 *
 * <p>Generates parameterized SQL queries for standalone searches, deduplication checks,
 * and linking capacity queries across {@code ug_family_member_property}, {@code ug_family_member_urban_property},
 * {@code ug_family_member_rural_property}, and {@code ug_family_member_property_owner}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Component
public class MemberPropertyQueryBuilder {

    /**
     * Query checking active citizen/member linkages for an urban property assessment ID.
     */
    public static final String SELECT_ACTIVE_LINKED_USERS_SQL =
            "SELECT p.id, p.family_id, p.member_id, p.user_uuid, p.tenant_id, u.upyog_property_id, p.created_time " +
            "FROM ug_family_member_property p " +
            "JOIN ug_family_member_urban_property u ON p.id = u.property_record_id " +
            "WHERE u.tenant_id = ? AND u.upyog_property_id = ? AND p.status = '" + FamilyConstants.STATUS_ACTIVE + "'";

    /**
     * Base query selecting member property joined with rural property specialization.
     */
    private static final String SELECT_RURAL_PROPERTY_BASE_SQL =
            "SELECT p.id AS p_id, p.family_id AS p_family_id, p.member_id AS p_member_id, p.user_uuid AS p_user_uuid, " +
            "p.tenant_id AS p_tenant_id, p.locality_type AS p_locality_type, p.ownership_type AS p_ownership_type, " +
            "p.declaration_confirmed AS p_declaration_confirmed, p.is_verified AS p_is_verified, " +
            "p.verification_source AS p_verification_source, p.verification_date AS p_verification_date, " +
            "p.document_id AS p_document_id, p.status AS p_status, p.additional_details AS p_additional_details, " +
            "p.created_by AS p_created_by, p.created_time AS p_created_time, p.last_modified_by AS p_last_modified_by, " +
            "p.last_modified_time AS p_last_modified_time, " +
            "r.gram_panchayat AS r_gram_panchayat, r.village_name AS r_village_name, r.ward_number AS r_ward_number, " +
            "r.property_address AS r_property_address, r.property_type AS r_property_type, " +
            "r.property_usage AS r_property_usage, r.survey_number AS r_survey_number " +
            "FROM ug_family_member_property p " +
            "LEFT JOIN ug_family_member_rural_property r ON p.id = r.property_record_id ";

    /**
     * Builds a parameterized search query for rural properties matching the provided criteria.
     *
     * @param criteria         search criteria filters
     * @param preparedStmtList accumulator list for binding prepared statement parameters
     * @return parameterized SQL query string
     */
    public String getRuralPropertySearchQuery(RuralPropertySearchCriteria criteria, List<Object> preparedStmtList) {
        StringBuilder query = new StringBuilder(SELECT_RURAL_PROPERTY_BASE_SQL);
        query.append("WHERE p.locality_type = '").append(FamilyConstants.LOCALITY_TYPE_RURAL).append("' ");

        if (criteria == null) {
            query.append("ORDER BY p.created_time DESC LIMIT ").append(FamilyConstants.DEFAULT_PROPERTY_SEARCH_LIMIT);
            return query.toString();
        }

        RuralPropertySearchCriteria effective = criteria.resolve();

        if (StringUtils.isNotBlank(effective.getTenantId())) {
            query.append("AND p.tenant_id = ? ");
            preparedStmtList.add(effective.getTenantId());
        }

        if (StringUtils.isNotBlank(effective.getFamilyId())) {
            query.append("AND p.family_id = ? ");
            preparedStmtList.add(effective.getFamilyId());
        }

        if (StringUtils.isNotBlank(effective.getMemberId())) {
            query.append("AND p.member_id = ? ");
            preparedStmtList.add(effective.getMemberId());
        }

        if (StringUtils.isNotBlank(effective.getUserUuid())) {
            query.append("AND p.user_uuid = ? ");
            preparedStmtList.add(effective.getUserUuid());
        } else if (effective.getUserUuids() != null && !effective.getUserUuids().isEmpty()) {
            query.append("AND p.user_uuid IN (");
            for (int i = 0; i < effective.getUserUuids().size(); i++) {
                query.append(i == 0 ? "?" : ", ?");
                preparedStmtList.add(effective.getUserUuids().get(i));
            }
            query.append(") ");
        }

        if (StringUtils.isNotBlank(effective.getId())) {
            query.append("AND p.id = ? ");
            preparedStmtList.add(effective.getId());
        } else if (effective.getIds() != null && !effective.getIds().isEmpty()) {
            query.append("AND p.id IN (");
            for (int i = 0; i < effective.getIds().size(); i++) {
                query.append(i == 0 ? "?" : ", ?");
                preparedStmtList.add(effective.getIds().get(i));
            }
            query.append(") ");
        }

        if (StringUtils.isNotBlank(effective.getSurveyNumber())) {
            query.append("AND r.survey_number = ? ");
            preparedStmtList.add(effective.getSurveyNumber());
        }

        if (StringUtils.isNotBlank(effective.getVillageName())) {
            query.append("AND LOWER(r.village_name) LIKE LOWER(?) ");
            preparedStmtList.add("%" + effective.getVillageName().trim() + "%");
        }

        if (StringUtils.isNotBlank(effective.getGramPanchayat())) {
            query.append("AND LOWER(r.gram_panchayat) LIKE LOWER(?) ");
            preparedStmtList.add("%" + effective.getGramPanchayat().trim() + "%");
        }

        if (StringUtils.isNotBlank(effective.getStatus())) {
            query.append("AND p.status = ? ");
            preparedStmtList.add(effective.getStatus());
        } else {
            query.append("AND p.status = '").append(FamilyConstants.STATUS_ACTIVE).append("' ");
        }

        query.append("ORDER BY p.created_time DESC ");

        int limit = effective.getLimit() != null && effective.getLimit() > 0 ? effective.getLimit() : FamilyConstants.DEFAULT_PROPERTY_SEARCH_LIMIT;
        int offset = effective.getOffset() != null && effective.getOffset() >= 0 ? effective.getOffset() : 0;
        query.append("LIMIT ? OFFSET ?");
        preparedStmtList.add(limit);
        preparedStmtList.add(offset);

        return query.toString();
    }
}
