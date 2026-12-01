-- ============================================================================
-- Migration: V20261127115500__migrate_existing_user_assets_to_family_member.sql
-- Description: Migrates existing property, income, and vehicle asset records
--              from ug_user_* tables into ug_family_member_* and ug_family_document.
--              Resolves family_id and member_id from ug_family_member using user_uuid.
-- Service: upyog-family-service
-- ============================================================================

DO $$
BEGIN
    -- 1. Migrate user documents to ug_family_document for members linked to an active family
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_document') THEN
        INSERT INTO ug_family_document (
            id, family_id, member_id, user_uuid, tenant_id,
            document_type, filestore_id, document_uid, file_name,
            reference_type, reference_id, active, additional_details,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT DISTINCT ON (d.id)
            d.id,
            m.family_id,
            m.member_id,
            d.user_uuid,
            d.tenant_id,
            d.document_type,
            d.filestore_id,
            d.document_uid,
            d.file_name,
            d.reference_type,
            d.reference_id,
            COALESCE(d.active, TRUE),
            d.additional_details,
            d.created_by,
            COALESCE(d.created_time, EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT,
            d.last_modified_by,
            COALESCE(d.last_modified_time, EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
        FROM ug_user_document d
        JOIN ug_family_member m ON d.user_uuid = m.user_uuid
        WHERE m.active = TRUE
        ON CONFLICT (id) DO UPDATE SET
            family_id = EXCLUDED.family_id,
            member_id = EXCLUDED.member_id,
            user_uuid = EXCLUDED.user_uuid,
            last_modified_by = EXCLUDED.last_modified_by,
            last_modified_time = EXCLUDED.last_modified_time;
            
        RAISE NOTICE 'Migrated attached documents from ug_user_document to ug_family_document';
    END IF;

    -- 2. Migrate properties from ug_user_property to ug_family_member_property
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_property') THEN
        INSERT INTO ug_family_member_property (
            id, family_id, member_id, user_uuid, tenant_id,
            locality_type, ownership_type, declaration_confirmed,
            is_verified, verification_source, verification_date,
            document_id, status, additional_details,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT DISTINCT ON (p.id)
            p.id,
            m.family_id,
            m.member_id,
            p.user_uuid,
            p.tenant_id,
            p.locality_type,
            p.ownership_type,
            COALESCE(p.declaration_confirmed, FALSE),
            FALSE, -- is_verified
            NULL,  -- verification_source
            NULL,  -- verification_date
            p.document_id,
            COALESCE(p.status, 'ACTIVE'),
            p.additional_details,
            p.created_by,
            p.created_time,
            p.last_modified_by,
            p.last_modified_time
        FROM ug_user_property p
        JOIN ug_family_member m ON p.user_uuid = m.user_uuid
        WHERE m.active = TRUE
        ON CONFLICT (id) DO UPDATE SET
            family_id = EXCLUDED.family_id,
            member_id = EXCLUDED.member_id,
            status = EXCLUDED.status,
            last_modified_by = EXCLUDED.last_modified_by,
            last_modified_time = EXCLUDED.last_modified_time;

        RAISE NOTICE 'Migrated base properties from ug_user_property to ug_family_member_property';
    END IF;

    -- 3. Migrate urban properties from ug_user_urban_property to ug_family_member_urban_property
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_urban_property') THEN
        INSERT INTO ug_family_member_urban_property (
            property_record_id, tenant_id, upyog_property_id,
            property_tax_amount, urban_address,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT
            u.property_record_id,
            u.tenant_id,
            u.upyog_property_id,
            COALESCE(u.property_tax_amount, 0.00),
            u.urban_address,
            u.created_by,
            u.created_time,
            u.last_modified_by,
            u.last_modified_time
        FROM ug_user_urban_property u
        JOIN ug_family_member_property fmp ON u.property_record_id = fmp.id
        ON CONFLICT (property_record_id) DO NOTHING;

        RAISE NOTICE 'Migrated urban properties to ug_family_member_urban_property';
    END IF;

    -- 4. Migrate rural properties from ug_user_rural_property to ug_family_member_rural_property
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_rural_property') THEN
        INSERT INTO ug_family_member_rural_property (
            property_record_id, tenant_id, gram_panchayat,
            village_name, ward_number, property_address,
            property_type, property_usage, survey_number,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT
            r.property_record_id,
            r.tenant_id,
            r.gram_panchayat,
            r.village_name,
            r.ward_number,
            r.property_address,
            r.property_type,
            r.property_usage,
            r.survey_number,
            r.created_by,
            r.created_time,
            r.last_modified_by,
            r.last_modified_time
        FROM ug_user_rural_property r
        JOIN ug_family_member_property fmp ON r.property_record_id = fmp.id
        ON CONFLICT (property_record_id) DO NOTHING;

        RAISE NOTICE 'Migrated rural properties to ug_family_member_rural_property';
    END IF;

    -- 5. Migrate property owners from ug_user_property_owner to ug_family_member_property_owner
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_property_owner') THEN
        INSERT INTO ug_family_member_property_owner (
            id, property_id, tenant_id, owner_type, user_uuid,
            active, additional_details,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT
            po.id,
            po.property_id,
            po.tenant_id,
            po.owner_type,
            po.user_uuid,
            COALESCE(po.active, TRUE),
            po.additional_details,
            po.created_by,
            po.created_time,
            po.last_modified_by,
            po.last_modified_time
        FROM ug_user_property_owner po
        JOIN ug_family_member_property fmp ON po.property_id = fmp.id
        ON CONFLICT (id) DO NOTHING;

        RAISE NOTICE 'Migrated property co-owners to ug_family_member_property_owner';
    END IF;

    -- 6. Migrate income declarations from ug_user_income to ug_family_member_income
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_income') THEN
        INSERT INTO ug_family_member_income (
            id, family_id, member_id, user_uuid, tenant_id,
            occupation, annual_income, identifier_type, identifier_value,
            is_verified, verification_source, verification_date,
            salary_proof_doc_id, tax_proof_doc_id, status, additional_details,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT DISTINCT ON (i.id)
            i.id,
            m.family_id,
            m.member_id,
            i.user_uuid,
            i.tenant_id,
            i.occupation,
            i.annual_income,
            i.identifier_type,
            i.identifier_value,
            COALESCE(i.is_verified, FALSE),
            i.verification_source,
            i.verification_date,
            i.salary_proof_doc_id,
            i.tax_proof_doc_id,
            COALESCE(i.status, 'ACTIVE'),
            i.additional_details,
            i.created_by,
            i.created_time,
            i.last_modified_by,
            i.last_modified_time
        FROM ug_user_income i
        JOIN ug_family_member m ON i.user_uuid = m.user_uuid
        WHERE m.active = TRUE
        ON CONFLICT (id) DO UPDATE SET
            family_id = EXCLUDED.family_id,
            member_id = EXCLUDED.member_id,
            annual_income = EXCLUDED.annual_income,
            is_verified = EXCLUDED.is_verified,
            verification_source = EXCLUDED.verification_source,
            verification_date = EXCLUDED.verification_date,
            status = EXCLUDED.status,
            last_modified_by = EXCLUDED.last_modified_by,
            last_modified_time = EXCLUDED.last_modified_time;

        RAISE NOTICE 'Migrated income declarations to ug_family_member_income';
    END IF;

    -- 7. Migrate vehicles from ug_user_vehicle to ug_family_member_vehicle
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'ug_user_vehicle') THEN
        INSERT INTO ug_family_member_vehicle (
            id, family_id, member_id, user_uuid, tenant_id,
            vehicle_number, purchase_date,
            is_verified, verification_source, verification_date,
            rc_doc_id, vehicle_type, maker_model, fuel_type, category,
            status, additional_details,
            created_by, created_time, last_modified_by, last_modified_time
        )
        SELECT DISTINCT ON (v.id)
            v.id,
            m.family_id,
            m.member_id,
            v.user_uuid,
            v.tenant_id,
            v.vehicle_number,
            v.purchase_date,
            COALESCE(v.is_verified, FALSE),
            v.validation_source, -- normalized to verification_source
            NULL,                 -- verification_date
            v.rc_doc_id,
            v.vehicle_type,
            v.maker_model,
            v.fuel_type,
            v.category,
            COALESCE(v.status, 'ACTIVE'),
            v.additional_details,
            v.created_by,
            v.created_time,
            v.last_modified_by,
            v.last_modified_time
        FROM ug_user_vehicle v
        JOIN ug_family_member m ON v.user_uuid = m.user_uuid
        WHERE m.active = TRUE
        ON CONFLICT (id) DO UPDATE SET
            family_id = EXCLUDED.family_id,
            member_id = EXCLUDED.member_id,
            is_verified = EXCLUDED.is_verified,
            verification_source = EXCLUDED.verification_source,
            status = EXCLUDED.status,
            last_modified_by = EXCLUDED.last_modified_by,
            last_modified_time = EXCLUDED.last_modified_time;

        RAISE NOTICE 'Migrated vehicles to ug_family_member_vehicle';
    END IF;
END $$;
