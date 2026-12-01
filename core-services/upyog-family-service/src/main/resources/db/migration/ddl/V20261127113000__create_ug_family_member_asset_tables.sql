-- ============================================================================
-- Migration: V20261127113000__create_ug_family_member_asset_tables.sql
-- Description: Creates 3NF member asset tables (property, vehicle, income)
--              in upyog-family-service, links documents to ug_family_document,
--              and adds member_id (IdGen) and is_approved (default false) to ug_family_member.
-- Service: upyog-family-service
-- ============================================================================

-- 1. Alter ug_family_member: add member_id (IdGen business ID) and is_approved (default FALSE)
ALTER TABLE ug_family_member
    ADD COLUMN IF NOT EXISTS member_id VARCHAR(64),
    ADD COLUMN IF NOT EXISTS is_approved BOOLEAN DEFAULT FALSE;

-- Backfill member_id for existing rows if any
UPDATE ug_family_member SET member_id = id WHERE member_id IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS idx_ug_family_member_member_id ON ug_family_member(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_family_member_approved ON ug_family_member(is_approved);

-- 2. Alter ug_family_document: enhance with member link and reference metadata
ALTER TABLE ug_family_document
    ADD COLUMN IF NOT EXISTS user_uuid VARCHAR(64),
    ADD COLUMN IF NOT EXISTS member_id VARCHAR(64),
    ADD COLUMN IF NOT EXISTS document_uid VARCHAR(128),
    ADD COLUMN IF NOT EXISTS file_name VARCHAR(256),
    ADD COLUMN IF NOT EXISTS reference_type VARCHAR(64),
    ADD COLUMN IF NOT EXISTS reference_id VARCHAR(64),
    ADD COLUMN IF NOT EXISTS additional_details JSONB;

CREATE INDEX IF NOT EXISTS idx_ug_family_doc_user ON ug_family_document(user_uuid);
CREATE INDEX IF NOT EXISTS idx_ug_family_doc_member ON ug_family_document(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_family_doc_ref ON ug_family_document(reference_type, reference_id);

-- 3. Base Family Member Property Table
CREATE TABLE IF NOT EXISTS ug_family_member_property (
    id VARCHAR(64) PRIMARY KEY,
    family_id VARCHAR(64) NOT NULL REFERENCES ug_family(family_id) ON DELETE CASCADE,
    member_id VARCHAR(64) REFERENCES ug_family_member(member_id) ON DELETE CASCADE,
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    locality_type VARCHAR(32) NOT NULL CHECK (locality_type IN ('URBAN', 'RURAL')),
    ownership_type VARCHAR(32) NOT NULL CHECK (ownership_type IN ('INDIVIDUAL', 'JOINT', 'ORGANISATION')),
    declaration_confirmed BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    document_id VARCHAR(64) REFERENCES ug_family_document(id) ON DELETE SET NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fmp_family_id ON ug_family_member_property(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_member_id ON ug_family_member_property(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_user_uuid ON ug_family_member_property(user_uuid);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_tenant ON ug_family_member_property(tenant_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_locality ON ug_family_member_property(locality_type);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_status ON ug_family_member_property(status);
CREATE INDEX IF NOT EXISTS idx_ug_fmp_doc_id ON ug_family_member_property(document_id);

-- 4. Urban Property Specialization (1:1 with ug_family_member_property)
CREATE TABLE IF NOT EXISTS ug_family_member_urban_property (
    property_record_id VARCHAR(64) PRIMARY KEY REFERENCES ug_family_member_property(id) ON DELETE CASCADE,
    tenant_id VARCHAR(64) NOT NULL,
    upyog_property_id VARCHAR(64) NOT NULL,
    property_tax_amount NUMERIC(12,2) DEFAULT 0.00,
    urban_address VARCHAR(512),
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fm_urban_prop_upyog_id ON ug_family_member_urban_property(upyog_property_id);
CREATE INDEX IF NOT EXISTS idx_ug_fm_urban_prop_tenant ON ug_family_member_urban_property(tenant_id);

-- 5. Rural Property Specialization (1:1 with ug_family_member_property)
CREATE TABLE IF NOT EXISTS ug_family_member_rural_property (
    property_record_id VARCHAR(64) PRIMARY KEY REFERENCES ug_family_member_property(id) ON DELETE CASCADE,
    tenant_id VARCHAR(64) NOT NULL,
    gram_panchayat VARCHAR(128) NOT NULL,
    village_name VARCHAR(128) NOT NULL,
    ward_number VARCHAR(64),
    property_address VARCHAR(512),
    property_type VARCHAR(64),
    property_usage VARCHAR(64),
    survey_number VARCHAR(128),
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fm_rural_prop_gp ON ug_family_member_rural_property(gram_panchayat);
CREATE INDEX IF NOT EXISTS idx_ug_fm_rural_prop_village ON ug_family_member_rural_property(village_name);
CREATE INDEX IF NOT EXISTS idx_ug_fm_rural_prop_survey ON ug_family_member_rural_property(survey_number);

-- 6. Property Co-Owners (Joint Owners and Organisation)
CREATE TABLE IF NOT EXISTS ug_family_member_property_owner (
    id VARCHAR(64) PRIMARY KEY,
    property_id VARCHAR(64) NOT NULL REFERENCES ug_family_member_property(id) ON DELETE CASCADE,
    tenant_id VARCHAR(64) NOT NULL,
    owner_type VARCHAR(32) NOT NULL CHECK (owner_type IN ('INDIVIDUAL', 'JOINT_OWNER', 'ORGANISATION')),
    user_uuid VARCHAR(64),
    active BOOLEAN DEFAULT TRUE,
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_owner_prop_id ON ug_family_member_property_owner(property_id);
CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_owner_uuid ON ug_family_member_property_owner(user_uuid);
CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_owner_type ON ug_family_member_property_owner(owner_type);

-- 7. Property Audit Table
CREATE TABLE IF NOT EXISTS ug_family_member_property_audit (
    audit_id VARCHAR(64) PRIMARY KEY,
    id VARCHAR(64) NOT NULL,
    family_id VARCHAR(64) NOT NULL,
    member_id VARCHAR(64),
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    locality_type VARCHAR(32) NOT NULL,
    ownership_type VARCHAR(32) NOT NULL,
    declaration_confirmed BOOLEAN,
    is_verified BOOLEAN,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    document_id VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_audit_id ON ug_family_member_property_audit(id);
CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_audit_family ON ug_family_member_property_audit(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_audit_member ON ug_family_member_property_audit(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fm_prop_audit_user ON ug_family_member_property_audit(user_uuid);

-- 8. Family Member Income Table
CREATE TABLE IF NOT EXISTS ug_family_member_income (
    id VARCHAR(64) PRIMARY KEY,
    family_id VARCHAR(64) NOT NULL REFERENCES ug_family(family_id) ON DELETE CASCADE,
    member_id VARCHAR(64) REFERENCES ug_family_member(member_id) ON DELETE CASCADE,
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    occupation VARCHAR(64) NOT NULL,
    annual_income NUMERIC(14,2) NOT NULL,
    identifier_type VARCHAR(32) NOT NULL CHECK (identifier_type IN ('PAN', 'TAN', 'GSTIN')),
    identifier_value VARCHAR(64),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    salary_proof_doc_id VARCHAR(64) REFERENCES ug_family_document(id) ON DELETE SET NULL,
    tax_proof_doc_id VARCHAR(64) REFERENCES ug_family_document(id) ON DELETE SET NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fmi_family_id ON ug_family_member_income(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_member_id ON ug_family_member_income(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_user_uuid ON ug_family_member_income(user_uuid);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_tenant ON ug_family_member_income(tenant_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_identifier ON ug_family_member_income(identifier_type, identifier_value);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_status ON ug_family_member_income(status);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_salary_doc ON ug_family_member_income(salary_proof_doc_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_tax_doc ON ug_family_member_income(tax_proof_doc_id);

-- 9. Income Audit Table
CREATE TABLE IF NOT EXISTS ug_family_member_income_audit (
    audit_id VARCHAR(64) PRIMARY KEY,
    id VARCHAR(64) NOT NULL,
    family_id VARCHAR(64) NOT NULL,
    member_id VARCHAR(64),
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    occupation VARCHAR(64) NOT NULL,
    annual_income NUMERIC(14,2) NOT NULL,
    identifier_type VARCHAR(32) NOT NULL,
    identifier_value VARCHAR(64),
    is_verified BOOLEAN,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    salary_proof_doc_id VARCHAR(64),
    tax_proof_doc_id VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fmi_audit_id ON ug_family_member_income_audit(id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_audit_family ON ug_family_member_income_audit(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_audit_member ON ug_family_member_income_audit(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmi_audit_user ON ug_family_member_income_audit(user_uuid);

-- 10. Family Member Vehicle Table
CREATE TABLE IF NOT EXISTS ug_family_member_vehicle (
    id VARCHAR(64) PRIMARY KEY,
    family_id VARCHAR(64) NOT NULL REFERENCES ug_family(family_id) ON DELETE CASCADE,
    member_id VARCHAR(64) REFERENCES ug_family_member(member_id) ON DELETE CASCADE,
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    vehicle_number VARCHAR(32) NOT NULL,
    purchase_date DATE,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    rc_doc_id VARCHAR(64) REFERENCES ug_family_document(id) ON DELETE SET NULL,
    vehicle_type VARCHAR(64),
    maker_model VARCHAR(128),
    fuel_type VARCHAR(32),
    category VARCHAR(32),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fmv_family_id ON ug_family_member_vehicle(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_member_id ON ug_family_member_vehicle(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_user_uuid ON ug_family_member_vehicle(user_uuid);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_tenant ON ug_family_member_vehicle(tenant_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_number ON ug_family_member_vehicle(vehicle_number);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_status ON ug_family_member_vehicle(status);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_rc_doc ON ug_family_member_vehicle(rc_doc_id);

-- 11. Vehicle Audit Table
CREATE TABLE IF NOT EXISTS ug_family_member_vehicle_audit (
    audit_id VARCHAR(64) PRIMARY KEY,
    id VARCHAR(64) NOT NULL,
    family_id VARCHAR(64) NOT NULL,
    member_id VARCHAR(64),
    user_uuid VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    vehicle_number VARCHAR(32) NOT NULL,
    purchase_date DATE,
    is_verified BOOLEAN,
    verification_source VARCHAR(64),
    verification_date BIGINT,
    rc_doc_id VARCHAR(64),
    vehicle_type VARCHAR(64),
    maker_model VARCHAR(128),
    fuel_type VARCHAR(32),
    category VARCHAR(32),
    status VARCHAR(32) NOT NULL,
    additional_details JSONB,
    created_by VARCHAR(64),
    created_time BIGINT NOT NULL,
    last_modified_by VARCHAR(64),
    last_modified_time BIGINT
);

CREATE INDEX IF NOT EXISTS idx_ug_fmv_audit_id ON ug_family_member_vehicle_audit(id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_audit_family ON ug_family_member_vehicle_audit(family_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_audit_member ON ug_family_member_vehicle_audit(member_id);
CREATE INDEX IF NOT EXISTS idx_ug_fmv_audit_user ON ug_family_member_vehicle_audit(user_uuid);
