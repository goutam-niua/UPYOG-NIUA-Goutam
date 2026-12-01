package org.upyog.family.web.contract.property;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.egov.common.contract.request.RequestInfo;

/**
 * Request payload for dispatching an SMS OTP to an urban property owner's registered contact.
 *
 * <p>Used to authenticate municipal property ownership before linking the property to a family member in UPYOG.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrbanPropertyOtpRequest {

    /**
     * Standard platform request header containing user authentication and audit metadata.
     */
    @JsonProperty("RequestInfo")
    private RequestInfo requestInfo;

    /**
     * Tenant identifier representing the urban local body / municipality (e.g. {@code pg.citya}).
     */
    @NotBlank(message = "tenantId is mandatory")
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Unique municipal property identifier from UPYOG Property Tax system (e.g. {@code PG-PT-1013-008987}).
     */
    @NotBlank(message = "propertyId is mandatory")
    @JsonProperty("propertyId")
    private String propertyId;

    /**
     * Target owner mobile number. Optional for single-owner properties (auto-selected).
     * Mandatory for multi-owner properties to designate which unlinked owner receives the OTP.
     */
    @JsonProperty("ownerMobileNumber")
    private String ownerMobileNumber;
}
