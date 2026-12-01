package org.upyog.family.domain.service.property;

import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateRequest;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyResponse;

/**
 * Service interface governing urban property ownership validation,
 * OTP dispatch, OTP verification, and consent validation and single-use consumption in UPYOG.
 *
 * <p>Extends {@link UrbanPropertyConsentValidator} in accordance with the <b>Interface Segregation Principle (ISP)</b>,
 * allowing clients requiring only consent checks to depend on the more focused interface.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface UrbanPropertyService extends UrbanPropertyConsentValidator {

    /**
     * Enforces individual and multiple-owner property linking rules, then dispatches OTP
     * to the property owner's assigned mobile number.
     *
     * @param request OTP request containing propertyId, tenantId, and optional owner mobile
     * @return response containing referenceId and masked mobile number
     */
    UrbanPropertyOtpResponse sendUrbanPropertyOtp(UrbanPropertyOtpRequest request);

    /**
     * Verifies the submitted OTP and generates an authorization consent token bound to the propertyId.
     *
     * @param request OTP verify request containing propertyId, referenceId, and OTP
     * @return response containing verified consent token and expiry
     */
    UrbanPropertyOtpVerifyResponse verifyUrbanPropertyOtp(UrbanPropertyOtpVerifyRequest request);

    /**
     * Validates whether a given consent token is active and valid for the specified propertyId.
     *
     * @param request consent validate request
     * @return validation response indicating token validity
     */
    UrbanPropertyConsentValidateResponse validateConsentToken(UrbanPropertyConsentValidateRequest request);

    /**
     * Internal programmatic validation of property consent token.
     *
     * @param propertyId   municipal property ID
     * @param consentToken token string
     * @return true if valid and unexpired, false otherwise
     */
    boolean validatePropertyConsentToken(String propertyId, String consentToken);

    /**
     * Programmatic consumption of single-use property consent token bound to citizen UUID and tenant.
     *
     * @param propertyId   municipal property identifier
     * @param consentToken single-use consent token string
     * @param callerUuid   UUID of citizen linking the property
     * @param tenantId     tenant identifier
     * @return true if successfully verified, within linking limit, and consumed
     */
    boolean consumeConsentToken(String propertyId, String consentToken, String callerUuid, String tenantId);
}
