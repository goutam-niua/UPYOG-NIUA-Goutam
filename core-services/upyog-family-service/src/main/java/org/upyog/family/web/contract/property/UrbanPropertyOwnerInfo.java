package org.upyog.family.web.contract.property;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Encapsulates ownership information for a municipal property owner from UPYOG Property Tax system.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrbanPropertyOwnerInfo {

    /**
     * Unique identifier / UUID of the property owner in Property Tax records.
     */
    @JsonProperty("uuid")
    private String uuid;

    /**
     * Full name of the property owner.
     */
    @JsonProperty("name")
    private String name;

    /**
     * Internal raw mobile number used strictly for OTP dispatch (never exposed in external JSON responses).
     */
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String rawMobileNumber;

    /**
     * Masked mobile number displayed to citizens for verification privacy (e.g. {@code 98*****321}).
     */
    @JsonProperty("maskedMobileNumber")
    private String maskedMobileNumber;

    /**
     * Flag indicating whether this owner is designated as the primary owner.
     */
    @JsonProperty("isPrimaryOwner")
    private Boolean isPrimaryOwner;

    /**
     * Ownership percentage held in the property asset.
     */
    @JsonProperty("ownershipPercentage")
    private Double ownershipPercentage;

    /**
     * Flag indicating whether this owner is already linked to an active family member in the system.
     */
    @JsonProperty("isLinked")
    private Boolean isLinked;
}
