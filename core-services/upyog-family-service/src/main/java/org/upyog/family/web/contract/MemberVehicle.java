package org.upyog.family.web.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Vehicle asset declaration model for a family member in UPYOG.
 *
 * <p>Encapsulates motor vehicle registration numbers, validation with national VAHAN registry,
 * vehicle class classifications, and Registration Certificate (RC) proofs stored in {@code ug_family_document}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberVehicle {

    /**
     * Unique internal UUID primary key for the vehicle record.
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
     * Citizen {@code uuid} of the family member owning the vehicle.
     */
    @JsonProperty("userUuid")
    private String userUuid;

    /**
     * Tenant identifier inherited from the parent household unit.
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Motor vehicle registration plate number (e.g. {@code DL01AB1234}).
     */
    @JsonProperty("vehicleNumber")
    private String vehicleNumber;

    /**
     * Purchase date formatted as {@code YYYY-MM-DD}.
     */
    @JsonProperty("purchaseDate")
    private String purchaseDate;

    /**
     * Flag indicating whether the vehicle ownership is digitally authenticated.
     */
    @JsonProperty("isVerified")
    private Boolean isVerified;

    /**
     * Verification registry source: {@code VAHAN}, {@code TRANSPORT_DEPT}, {@code MANUAL}.
     */
    @JsonProperty("verificationSource")
    private String verificationSource;

    /**
     * Epoch millisecond timestamp when vehicle verification occurred.
     */
    @JsonProperty("verificationDate")
    private Long verificationDate;

    /**
     * Vehicle category code: {@code 2_WHEELER}, {@code 4_WHEELER}, {@code COMMERCIAL}, etc.
     */
    @JsonProperty("vehicleType")
    private String vehicleType;

    /**
     * Vehicle manufacturer and model description (e.g. {@code Maruti Brezza ZXi}).
     */
    @JsonProperty("makerModel")
    private String makerModel;

    /**
     * Fuel type of the vehicle (e.g. PETROL, DIESEL, ELECTRIC, CNG, HYBRID).
     */
    @JsonProperty("fuelType")
    private String fuelType;

    /**
     * Vehicle classification category (e.g. 2_WHEELER, 4_WHEELER, COMMERCIAL, LMV, HMV).
     */
    @JsonProperty("category")
    private String category;

    /**
     * Attached Registration Certificate (RC) proof stored in {@code ug_family_document}.
     */
    @Valid
    @JsonProperty("rcDocument")
    private FamilyDocument rcDocument;

    /**
     * Lifecycle operational status (e.g. {@code ACTIVE}, {@code INACTIVE}).
     */
    @JsonProperty("status")
    private String status;

    /**
     * Dynamic JSON metadata for insurance or fitness certificate attributes.
     */
    @JsonProperty("additionalDetails")
    private Object additionalDetails;

    /**
     * Standard UPYOG audit metadata tracking creation and modification actor UUIDs and timestamps.
     */
    @JsonProperty("auditDetails")
    private AuditDetails auditDetails;
}
