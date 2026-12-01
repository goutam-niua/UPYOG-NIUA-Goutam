package org.upyog.family.web.contract.property;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates urban property assessment details, registered owners, and linking eligibility from UPYOG Property Tax records.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrbanPropertyInfo {

    /**
     * Unique property assessment identifier assigned by Property Tax service.
     */
    @JsonProperty("propertyId")
    private String propertyId;

    /**
     * Tenant identifier for the municipality where the property is situated.
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Current workflow / assessment status of the property (e.g. ACTIVE, INWORKFLOW).
     */
    @JsonProperty("status")
    private String status;

    /**
     * Property classification type (e.g. BUILTUP.SHAREDPROPERTY, VACANT).
     */
    @JsonProperty("propertyType")
    private String propertyType;

    /**
     * Ownership category (e.g. INDIVIDUAL.SINGLEOWNER, INDIVIDUAL.MULTIPLEOWNERS, JOINT).
     */
    @JsonProperty("ownershipCategory")
    private String ownershipCategory;

    /**
     * Formatted civic/door/locality municipal address of the urban property.
     */
    @JsonProperty("urbanAddress")
    private String urbanAddress;

    /**
     * Total number of registered owners recorded in Property Tax records.
     */
    @JsonProperty("totalOwners")
    private Integer totalOwners;

    /**
     * Number of family member profiles currently linked to this property in the database.
     */
    @JsonProperty("linkedOwnersCount")
    private Integer linkedOwnersCount;

    /**
     * Indicates whether this property can currently accept another family member linkage.
     * True if single-owner and unlinked, or multi-owner with available unlinked owner capacity.
     */
    @JsonProperty("eligibleForLinking")
    private Boolean eligibleForLinking;

    /**
     * List of registered property owners with masked contact details and linkage flags.
     */
    @JsonProperty("owners")
    @Builder.Default
    private List<UrbanPropertyOwnerInfo> owners = new ArrayList<>();
}
