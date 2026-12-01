package org.upyog.family.web.contract.property;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.egov.common.contract.response.ResponseInfo;

/**
 * Response payload confirming OTP dispatch to property owner.
 *
 * <p>Provides tracking reference ID and masked mobile number for verification security.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrbanPropertyOtpResponse {

    /**
     * Standard platform response header indicating API execution status.
     */
    @JsonProperty("ResponseInfo")
    private ResponseInfo responseInfo;

    /**
     * Unique session reference ID generated for tracking this OTP challenge (e.g. {@code PROP-REF-a1b2c3d4}).
     */
    @JsonProperty("referenceId")
    private String referenceId;

    /**
     * Municipal property identifier for which the OTP challenge was initiated.
     */
    @JsonProperty("propertyId")
    private String propertyId;

    /**
     * Masked mobile number of the property owner who was sent the OTP (e.g. {@code 98*****321}).
     */
    @JsonProperty("maskedMobileNumber")
    private String maskedMobileNumber;

    /**
     * Human-readable descriptive status message.
     */
    @JsonProperty("message")
    private String message;
}
