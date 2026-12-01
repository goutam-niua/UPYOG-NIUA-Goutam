package org.upyog.family.web.contract.property;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.egov.common.contract.request.RequestInfo;

/**
 * Request payload to validate an issued property consent token.
 *
 * <p>Used internally or by client applications to verify that a {@code consentToken} is authentic,
 * unexpired, and correctly mapped to the target {@code propertyId}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrbanPropertyConsentValidateRequest {

    /**
     * Standard platform request header containing user authentication and audit metadata.
     */
    @JsonProperty("RequestInfo")
    private RequestInfo requestInfo;

    /**
     * Unique municipal property identifier whose verification status is being validated.
     */
    @NotBlank(message = "propertyId is mandatory")
    @JsonProperty("propertyId")
    private String propertyId;

    /**
     * Consent token issued upon successful OTP verification.
     */
    @NotBlank(message = "consentToken is mandatory")
    @JsonProperty("consentToken")
    private String consentToken;
}
