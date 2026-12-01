package org.upyog.family.domain.service.property;

/**
 * Segregated client contract for validating and consuming municipal property consent tokens.
 *
 * <p>Enforces the <b>Interface Segregation Principle (ISP)</b> so that domain validators
 * (such as {@link org.upyog.family.domain.validator.FamilyValidator}) are not forced to depend
 * on OTP sending, verifying, or full property management operations.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface UrbanPropertyConsentValidator {

    /**
     * Validates whether a property consent token is active and unexpired for the specified property ID.
     *
     * @param propertyId   municipal property identifier
     * @param consentToken consent token string
     * @return true if valid and unexpired; false otherwise
     */
    boolean validatePropertyConsentToken(String propertyId, String consentToken);

    /**
     * Consumes a single-use consent token during household asset binding.
     *
     * @param propertyId   municipal property identifier
     * @param consentToken single-use authorization consent token
     * @param callerUuid   UUID of citizen linking the property
     * @param tenantId     municipal tenant identifier
     * @return true if successfully consumed; false otherwise
     */
    boolean consumeConsentToken(String propertyId, String consentToken, String callerUuid, String tenantId);
}
