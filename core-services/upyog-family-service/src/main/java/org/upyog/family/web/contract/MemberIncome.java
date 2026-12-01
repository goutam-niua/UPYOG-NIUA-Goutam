package org.upyog.family.web.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Income and employment declaration model for a family member in UPYOG.
 *
 * <p>Encapsulates annual income figures, fiscal identity proofs (PAN, GSTIN),
 * third-party digital verifications (DigiLocker, GSTN), and salary documentation
 * stored in {@code ug_family_document}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberIncome {

    /**
     * Unique internal UUID primary key for the income record.
     */
    @JsonProperty("id")
    private String id;

    /**
     * Business identifier of the parent family unit (e.g. {@code FAM-2026-0001}).
     */
    @JsonProperty("familyId")
    private String familyId;

    /**
     * Business identifier of the declaring family member (e.g. {@code FAM-MBR-2026-000001}).
     */
    @JsonProperty("memberId")
    private String memberId;

    /**
     * Citizen {@code uuid} of the family member declaring income.
     */
    @JsonProperty("userUuid")
    private String userUuid;

    /**
     * Tenant identifier inherited from the parent household unit.
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Occupation code dynamically validated against MDMS (e.g. {@code SALARIED}, {@code BUSINESS}).
     */
    @JsonProperty("occupation")
    private String occupation;

    /**
     * Declared annual individual income amount.
     */
    @JsonProperty("annualIncome")
    private BigDecimal annualIncome;

    /**
     * Tax identity document type: {@code PAN}, {@code TAN}, {@code GSTIN}.
     */
    @JsonProperty("identifierType")
    private String identifierType;

    /**
     * Masked or verified fiscal identifier string (e.g. {@code AFZPK7190K}).
     */
    @JsonProperty("identifierValue")
    private String identifierValue;

    /**
     * Flag indicating whether the declared income source has been digitally verified.
     */
    @JsonProperty("isVerified")
    private Boolean isVerified;

    /**
     * Verification provider: {@code DIGILOCKER}, {@code GSTN}, {@code INCOME_TAX_PORTAL}, {@code MANUAL}.
     */
    @JsonProperty("verificationSource")
    private String verificationSource;

    /**
     * Epoch millisecond timestamp when income verification occurred.
     */
    @JsonProperty("verificationDate")
    private Long verificationDate;

    /**
     * Attached salary slip or employer certificate stored in {@code ug_family_document}.
     */
    @Valid
    @JsonProperty("salaryProofDocument")
    private FamilyDocument salaryProofDocument;

    /**
     * Attached PAN card, GST registration certificate, or tax assessment stored in {@code ug_family_document}.
     */
    @Valid
    @JsonProperty("taxProofDocument")
    private FamilyDocument taxProofDocument;

    /**
     * Lifecycle operational status (e.g. {@code ACTIVE}, {@code INACTIVE}).
     */
    @JsonProperty("status")
    private String status;

    /**
     * Dynamic JSON metadata for employer details or industry sub-categories.
     */
    @JsonProperty("additionalDetails")
    private Object additionalDetails;

    /**
     * Standard UPYOG audit metadata tracking creation and modification actor UUIDs and timestamps.
     */
    @JsonProperty("auditDetails")
    private AuditDetails auditDetails;
}
