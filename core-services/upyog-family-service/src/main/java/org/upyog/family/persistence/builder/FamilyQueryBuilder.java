package org.upyog.family.persistence.builder;

import org.apache.commons.lang3.StringUtils;
import org.egov.tracer.model.CustomException;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.web.contract.FamilySearchCriteria;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * SQL Query Builder for Family and Member search operations against ug_ tables in UPYOG.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Component
public class FamilyQueryBuilder {

    private final FamilyConfiguration configuration;

    public static final String INSERT_FAMILY_SQL =
            "INSERT INTO ug_family (id, family_id, tenant_id, head_user_uuid, category, "
            + "status, family_type, additional_details, created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?)";

    public static final String INSERT_FAMILY_AUDIT_SQL =
            "INSERT INTO ug_family_audit (id, family_id, tenant_id, head_user_uuid, category, "
            + "status, family_type, additional_details, created_by, created_time, last_modified_by, last_modified_time) "
            + "SELECT id, family_id, tenant_id, head_user_uuid, category, "
            + "status, family_type, additional_details, created_by, created_time, last_modified_by, last_modified_time "
            + "FROM ug_family WHERE family_id = ?";

    public static final String INSERT_MEMBER_SQL =
            "INSERT INTO ug_family_member (id, member_id, family_id, tenant_id, user_uuid, relationship_with_head, "
            + "is_head, is_verified, is_approved, active, status, exit_reason, exit_date, consent_token, consent_date, "
            + "effective_from, effective_to, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?)";

    public static final String INSERT_DOC_SQL =
            "INSERT INTO ug_family_document (id, family_id, member_id, user_uuid, tenant_id, document_type, filestore_id, "
            + "document_uid, file_name, reference_type, reference_id, active, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?)";

    public static final String UPDATE_FAMILY_SQL =
            "UPDATE ug_family SET head_user_uuid = ?, category = ?, "
            + "status = ?, family_type = ?, additional_details = ?::jsonb, last_modified_by = ?, last_modified_time = ? "
            + "WHERE family_id = ?";

    public static final String UPDATE_MEMBER_SQL =
            "UPDATE ug_family_member SET member_id = ?, user_uuid = ?, relationship_with_head = ?, is_head = ?, is_verified = ?, "
            + "is_approved = ?, active = ?, status = ?, exit_reason = ?, exit_date = ?, consent_token = ?, consent_date = ?, "
            + "effective_from = ?, effective_to = ?, additional_details = ?::jsonb, "
            + "last_modified_by = ?, last_modified_time = ? WHERE id = ?";

    public static final String UPDATE_DOC_SQL =
            "UPDATE ug_family_document SET member_id = ?, user_uuid = ?, document_type = ?, filestore_id = ?, "
            + "document_uid = ?, file_name = ?, reference_type = ?, reference_id = ?, active = ?, "
            + "additional_details = ?::jsonb, last_modified_by = ?, last_modified_time = ? WHERE id = ?";

    public static final String INSERT_MEMBER_PROPERTY_SQL =
            "INSERT INTO ug_family_member_property (id, family_id, member_id, user_uuid, tenant_id, "
            + "locality_type, ownership_type, declaration_confirmed, is_verified, verification_source, verification_date, "
            + "document_id, status, additional_details, created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO UPDATE SET locality_type = EXCLUDED.locality_type, "
            + "ownership_type = EXCLUDED.ownership_type, declaration_confirmed = EXCLUDED.declaration_confirmed, "
            + "is_verified = EXCLUDED.is_verified, verification_source = EXCLUDED.verification_source, "
            + "verification_date = EXCLUDED.verification_date, document_id = EXCLUDED.document_id, "
            + "status = EXCLUDED.status, additional_details = EXCLUDED.additional_details, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String INSERT_MEMBER_URBAN_PROPERTY_SQL =
            "INSERT INTO ug_family_member_urban_property (property_record_id, tenant_id, upyog_property_id, "
            + "property_tax_amount, urban_address, created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (property_record_id) DO UPDATE SET upyog_property_id = EXCLUDED.upyog_property_id, "
            + "property_tax_amount = EXCLUDED.property_tax_amount, urban_address = EXCLUDED.urban_address, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String INSERT_MEMBER_RURAL_PROPERTY_SQL =
            "INSERT INTO ug_family_member_rural_property (property_record_id, tenant_id, gram_panchayat, "
            + "village_name, ward_number, property_address, property_type, property_usage, survey_number, "
            + "created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (property_record_id) DO UPDATE SET gram_panchayat = EXCLUDED.gram_panchayat, "
            + "village_name = EXCLUDED.village_name, ward_number = EXCLUDED.ward_number, "
            + "property_address = EXCLUDED.property_address, property_type = EXCLUDED.property_type, "
            + "property_usage = EXCLUDED.property_usage, survey_number = EXCLUDED.survey_number, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String INSERT_MEMBER_PROPERTY_OWNER_SQL =
            "INSERT INTO ug_family_member_property_owner (id, property_id, tenant_id, owner_type, "
            + "user_uuid, active, additional_details, created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO UPDATE SET active = EXCLUDED.active, additional_details = EXCLUDED.additional_details, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String INSERT_MEMBER_INCOME_SQL =
            "INSERT INTO ug_family_member_income (id, family_id, member_id, user_uuid, tenant_id, "
            + "occupation, annual_income, identifier_type, identifier_value, is_verified, verification_source, "
            + "verification_date, salary_proof_doc_id, tax_proof_doc_id, status, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO UPDATE SET occupation = EXCLUDED.occupation, annual_income = EXCLUDED.annual_income, "
            + "identifier_type = EXCLUDED.identifier_type, identifier_value = EXCLUDED.identifier_value, "
            + "is_verified = EXCLUDED.is_verified, verification_source = EXCLUDED.verification_source, "
            + "verification_date = EXCLUDED.verification_date, salary_proof_doc_id = EXCLUDED.salary_proof_doc_id, "
            + "tax_proof_doc_id = EXCLUDED.tax_proof_doc_id, status = EXCLUDED.status, "
            + "additional_details = EXCLUDED.additional_details, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String INSERT_MEMBER_VEHICLE_SQL =
            "INSERT INTO ug_family_member_vehicle (id, family_id, member_id, user_uuid, tenant_id, "
            + "vehicle_number, purchase_date, is_verified, verification_source, verification_date, "
            + "rc_doc_id, vehicle_type, maker_model, fuel_type, category, status, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO UPDATE SET vehicle_number = EXCLUDED.vehicle_number, purchase_date = EXCLUDED.purchase_date, "
            + "is_verified = EXCLUDED.is_verified, verification_source = EXCLUDED.verification_source, "
            + "verification_date = EXCLUDED.verification_date, rc_doc_id = EXCLUDED.rc_doc_id, "
            + "vehicle_type = EXCLUDED.vehicle_type, maker_model = EXCLUDED.maker_model, "
            + "fuel_type = EXCLUDED.fuel_type, category = EXCLUDED.category, status = EXCLUDED.status, "
            + "additional_details = EXCLUDED.additional_details, "
            + "last_modified_by = EXCLUDED.last_modified_by, last_modified_time = EXCLUDED.last_modified_time";

    public static final String SELECT_PROPERTIES_BY_FAMILY_ID_SQL =
            "SELECT p.id as p_id, p.family_id as p_family_id, p.member_id as p_member_id, p.user_uuid as p_user_uuid, "
            + "p.tenant_id as p_tenant_id, p.locality_type as p_locality_type, p.ownership_type as p_ownership_type, "
            + "p.declaration_confirmed as p_declaration_confirmed, p.is_verified as p_is_verified, "
            + "p.verification_source as p_verification_source, p.verification_date as p_verification_date, "
            + "p.document_id as p_document_id, p.status as p_status, p.additional_details as p_additional_details, "
            + "p.created_by as p_created_by, p.created_time as p_created_time, p.last_modified_by as p_last_modified_by, p.last_modified_time as p_last_modified_time, "
            + "u.upyog_property_id as u_upyog_property_id, u.property_tax_amount as u_property_tax_amount, u.urban_address as u_urban_address, "
            + "r.gram_panchayat as r_gram_panchayat, r.village_name as r_village_name, r.ward_number as r_ward_number, "
            + "r.property_address as r_property_address, r.property_type as r_property_type, r.property_usage as r_property_usage, r.survey_number as r_survey_number "
            + "FROM ug_family_member_property p "
            + "LEFT JOIN ug_family_member_urban_property u ON p.id = u.property_record_id "
            + "LEFT JOIN ug_family_member_rural_property r ON p.id = r.property_record_id "
            + "WHERE p.family_id = ? AND p.status = 'ACTIVE'";

    public static final String SELECT_PROPERTY_OWNERS_BY_PROPERTY_ID_SQL =
            "SELECT id, property_id, tenant_id, owner_type, user_uuid, active, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time "
            + "FROM ug_family_member_property_owner WHERE property_id = ? AND active = TRUE";

    public static final String SELECT_INCOME_BY_FAMILY_ID_SQL =
            "SELECT id, family_id, member_id, user_uuid, tenant_id, occupation, annual_income, "
            + "identifier_type, identifier_value, is_verified, verification_source, verification_date, "
            + "salary_proof_doc_id, tax_proof_doc_id, status, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time "
            + "FROM ug_family_member_income WHERE family_id = ? AND status = 'ACTIVE'";

    public static final String SELECT_VEHICLES_BY_FAMILY_ID_SQL =
            "SELECT id, family_id, member_id, user_uuid, tenant_id, vehicle_number, purchase_date, "
            + "is_verified, verification_source, verification_date, rc_doc_id, vehicle_type, maker_model, "
            + "fuel_type, category, status, additional_details, "
            + "created_by, created_time, last_modified_by, last_modified_time "
            + "FROM ug_family_member_vehicle WHERE family_id = ? AND status = 'ACTIVE'";

    public static final String INSERT_LINEAGE_SQL =
            "INSERT INTO ug_family_lineage (id, parent_family_id, child_family_id, action_type, reason, created_time) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    public static final String SELECT_LINEAGE_BY_FAMILY_ID_SQL =
            "SELECT id, parent_family_id, child_family_id, action_type, reason, created_time "
            + "FROM ug_family_lineage WHERE parent_family_id = ? OR child_family_id = ? ORDER BY created_time DESC";

    public static final String EXISTS_MEMBER_SQL =
            "SELECT count(1) FROM ug_family_member WHERE id = ?";

    public static final String EXISTS_DOC_SQL =
            "SELECT count(1) FROM ug_family_document WHERE id = ?";

    private static final String BASE_FAMILY_SELECT_FIELDS =
            "SELECT f.id as f_id, f.family_id as f_family_id, f.tenant_id as f_tenant_id, "
            + "f.head_user_uuid as f_head_user_uuid, f.category as f_category, "
            + "f.status as f_status, f.family_type as f_family_type, "
            + "f.application_status as f_application_status, "
            + "f.application_no as f_application_no, "
            + "f.approved_by as f_approved_by, "
            + "f.approval_date as f_approval_date, "
            + "f.family_certificate_id as f_family_certificate_id, "
            + "f.family_address_property_id as f_family_address_property_id, "
            + "f.family_source as f_family_source, "
            + "f.additional_details as f_additional_details, f.created_by as f_created_by, "
            + "f.created_time as f_created_time, f.last_modified_by as f_last_modified_by, "
            + "f.last_modified_time as f_last_modified_time, "
            + "m.id as m_id, m.member_id as m_member_id, m.family_id as m_family_id, m.tenant_id as m_tenant_id, "
            + "m.user_uuid as m_user_uuid, m.relationship_with_head as m_relationship, "
            + "m.is_head as m_is_head, m.is_verified as m_is_verified, m.is_approved as m_is_approved, m.active as m_active, "
            + "m.status as m_status, m.exit_reason as m_exit_reason, m.exit_date as m_exit_date, "
            + "m.consent_token as m_consent_token, m.consent_date as m_consent_date, "
            + "m.effective_from as m_effective_from, m.effective_to as m_effective_to, "
            + "m.additional_details as m_additional_details, m.created_by as m_created_by, "
            + "m.created_time as m_created_time, m.last_modified_by as m_last_modified_by, "
            + "m.last_modified_time as m_last_modified_time, "
            + "d.id as d_id, d.family_id as d_family_id, d.member_id as d_member_id, d.user_uuid as d_user_uuid, "
            + "d.tenant_id as d_tenant_id, d.document_type as d_document_type, d.filestore_id as d_filestore_id, "
            + "d.document_uid as d_document_uid, d.file_name as d_file_name, "
            + "d.reference_type as d_reference_type, d.reference_id as d_reference_id, "
            + "d.active as d_active, d.additional_details as d_additional_details, "
            + "d.created_by as d_created_by, d.created_time as d_created_time, "
            + "d.last_modified_by as d_last_modified_by, d.last_modified_time as d_last_modified_time ";

    @Autowired
    /**
     * Constructs a FamilyQueryBuilder with the injected family service configuration.
     *
     * @param configuration family module configuration for limits and offsets
     */
    public FamilyQueryBuilder(FamilyConfiguration configuration) {
        this.configuration = configuration;
    }

    /**
     * Builds dynamic parameterized SQL query for searching Family units based on criteria in UPYOG.
     * Appends query parameters to preparedStmtList to prevent SQL injection vulnerabilities.
     *
     * @param criteria query search filter object
     * @param preparedStmtList list accumulating query argument values
     * @return parameterized SQL query string
     */
    public String getFamilySearchQuery(FamilySearchCriteria criteria, List<Object> preparedStmtList) {
        StringBuilder query = new StringBuilder(BASE_FAMILY_SELECT_FIELDS);
        query.append("FROM (SELECT f.* FROM ug_family f ");

        StringBuilder whereClause = new StringBuilder();

        if (StringUtils.isNotBlank(criteria.getTenantId())) {
            addClause(whereClause);
            whereClause.append("f.tenant_id = ? ");
            preparedStmtList.add(criteria.getTenantId());
        }

        if (StringUtils.isNotBlank(criteria.getFamilyId())) {
            addClause(whereClause);
            whereClause.append("f.family_id = ? ");
            preparedStmtList.add(criteria.getFamilyId());
        }

        if (criteria.getFamilyIds() != null && !criteria.getFamilyIds().isEmpty()) {
            addClause(whereClause);
            whereClause.append("f.family_id IN (");
            for (int i = 0; i < criteria.getFamilyIds().size(); i++) {
                whereClause.append("?");
                if (i < criteria.getFamilyIds().size() - 1) {
                    whereClause.append(", ");
                }
                preparedStmtList.add(criteria.getFamilyIds().get(i));
            }
            whereClause.append(") ");
        }

        if (StringUtils.isNotBlank(criteria.getHeadUserUuid())) {
            addClause(whereClause);
            whereClause.append("f.head_user_uuid = ? ");
            preparedStmtList.add(criteria.getHeadUserUuid());
        }

        if (StringUtils.isNotBlank(criteria.getCategory())) {
            addClause(whereClause);
            whereClause.append("f.category = ? ");
            preparedStmtList.add(criteria.getCategory());
        }

        if (criteria.getStatus() != null) {
            addClause(whereClause);
            whereClause.append("f.status = ? ");
            preparedStmtList.add(criteria.getStatus().name());
        }

        if (StringUtils.isNotBlank(criteria.getFamilyType())) {
            addClause(whereClause);
            whereClause.append("f.family_type = ? ");
            preparedStmtList.add(criteria.getFamilyType());
        }

        if (StringUtils.isNotBlank(criteria.getApplicationStatus())) {
            addClause(whereClause);
            whereClause.append("f.application_status = ? ");
            preparedStmtList.add(criteria.getApplicationStatus());
        }

        if (StringUtils.isNotBlank(criteria.getApplicationNo())) {
            addClause(whereClause);
            whereClause.append("f.application_no = ? ");
            preparedStmtList.add(criteria.getApplicationNo());
        }

        if (StringUtils.isNotBlank(criteria.getMemberUserUuid())) {
            addClause(whereClause);
            whereClause.append("f.family_id IN (SELECT family_id FROM ug_family_member WHERE user_uuid = ? AND active = true) ");
            preparedStmtList.add(criteria.getMemberUserUuid());
        }

        if (criteria.getMemberUserUuids() != null && !criteria.getMemberUserUuids().isEmpty()) {
            addClause(whereClause);
            addMemberUserUuidsClause(whereClause, criteria.getMemberUserUuids(), preparedStmtList);
        }

        if (whereClause.length() > 0) {
            query.append("WHERE ").append(whereClause);
        }

        query.append("ORDER BY f.created_time DESC ");

        if (configuration == null || configuration.getMaxLimit() == null || configuration.getDefaultLimit() == null || configuration.getDefaultOffset() == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_REQUEST, "Family pagination configurations are missing");
        }

        int limit = (criteria.getLimit() != null && criteria.getLimit() > 0)
                ? Math.min(criteria.getLimit(), configuration.getMaxLimit())
                : configuration.getDefaultLimit();

        int offset = (criteria.getOffset() != null && criteria.getOffset() >= 0)
                ? criteria.getOffset()
                : configuration.getDefaultOffset();

        query.append("LIMIT ? OFFSET ?) f ")
             .append("LEFT JOIN ug_family_member m ON f.family_id = m.family_id ")
             .append("LEFT JOIN ug_family_document d ON f.family_id = d.family_id ")
             .append("ORDER BY f.created_time DESC, m.created_time ASC ");

        preparedStmtList.add(limit);
        preparedStmtList.add(offset);

        return query.toString();
    }

    /**
     * Builds parameterized SQL query to retrieve active family IDs where a given user UUID is an active member in UPYOG.
     *
     * @param userUuid citizen user UUID
     * @param preparedStmtList list accumulating query argument values
     * @return parameterized SQL query string
     */
    public String getActiveFamilyByMemberUuidQuery(String userUuid, List<Object> preparedStmtList) {
        preparedStmtList.add(userUuid);
        return "SELECT f.family_id FROM ug_family f "
                + "JOIN ug_family_member m ON f.family_id = m.family_id "
                + "WHERE m.user_uuid = ? AND m.active = true AND f.status = 'ACTIVE'";
    }

    /**
     * Appends an 'AND' keyword to the WHERE clause builder if preceding conditions already exist.
     *
     * @param whereClause StringBuilder accumulating WHERE conditions
     */
    private void addClause(StringBuilder whereClause) {
        if (whereClause.length() > 0) {
            whereClause.append("AND ");
        }
    }

    /**
     * Appends an IN clause filtering families having active members matching the given list of user UUIDs.
     *
     * @param whereClause StringBuilder accumulating WHERE conditions
     * @param memberUserUuids list of citizen user UUIDs to filter on
     * @param preparedStmtList list accumulating prepared statement parameters
     */
    private void addMemberUserUuidsClause(StringBuilder whereClause, List<String> memberUserUuids, List<Object> preparedStmtList) {
        whereClause.append("f.family_id IN (SELECT family_id FROM ug_family_member WHERE user_uuid IN (");
        for (int i = 0; i < memberUserUuids.size(); i++) {
            whereClause.append("?");
            if (i < memberUserUuids.size() - 1) {
                whereClause.append(", ");
            }
            preparedStmtList.add(memberUserUuids.get(i));
        }
        whereClause.append(") AND active = true) ");
    }
}
