package org.upyog.family.web.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Universal document proof contract in UPYOG (Address proof, BPL certificate,
 * property deed, vehicle RC, salary slip, tax proof).
 *
 * <p>Maps to the {@code ug_family_document} table referencing files persisted in UPYOG FileStore.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FamilyDocument {

    /**
     * Unique internal UUID primary key for the document record in {@code ug_family_document}.
     */
    @JsonProperty("id")
    private String id;

    /**
     * The unique business identifier of the associated family unit (e.g. {@code FAM-2026-0001}).
     */
    @JsonProperty("familyId")
    private String familyId;

    /**
     * The business identifier of the associated family member (e.g. {@code FAM-MBR-2026-000001}).
     */
    @JsonProperty("memberId")
    private String memberId;

    /**
     * Citizen {@code uuid} of the document owner.
     */
    @JsonProperty("userUuid")
    private String userUuid;

    /**
     * Tenant identifier scoping the document (e.g. {@code pg.citya}).
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Category of the document proof (e.g. {@code ADDRESS_PROOF}, {@code BPL_CERTIFICATE}, {@code VEHICLE_RC}, {@code SALARY_PROOF}).
     */
    @NotBlank(message = "Document type is mandatory")
    @JsonProperty("documentType")
    private String documentType;

    /**
     * FileStore ID referencing the binary file stored in the UPYOG FileStore service.
     */
    @NotBlank(message = "FileStore ID is mandatory")
    @JsonProperty("filestoreId")
    private String filestoreId;

    /**
     * Official document identifier or certificate serial number (e.g. masked Aadhaar, RC number, PAN).
     */
    @JsonProperty("documentUid")
    private String documentUid;

    /**
     * Original upload filename (e.g. {@code rc_certificate.pdf}).
     */
    @JsonProperty("fileName")
    private String fileName;

    /**
     * Domain classification: {@code FAMILY}, {@code PROPERTY}, {@code INCOME}, or {@code VEHICLE}.
     */
    @JsonProperty("referenceType")
    private String referenceType;

    /**
     * Primary key or business identifier of the target domain entity linked to this document.
     */
    @JsonProperty("referenceId")
    private String referenceId;

    /**
     * Active state flag for the document proof (supports soft-deletion).
     */
    @JsonProperty("active")
    private Boolean active;

    /**
     * Dynamic extensible JSON metadata (e.g. OCR verification scores, issuing authority, expiry date).
     */
    @JsonProperty("additionalDetails")
    private Object additionalDetails;

    /**
     * Standard UPYOG audit metadata recording creator and modification timestamps.
     */
    @JsonProperty("auditDetails")
    private AuditDetails auditDetails;
}
