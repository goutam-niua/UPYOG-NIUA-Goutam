package org.upyog.family.domain.service.property;

/**
 * Interface contract governing thread-safe management of property OTP challenges, rate-limiting,
 * and verified authorization consent tokens.
 *
 * <p>Enforces the <b>Dependency Inversion Principle (DIP)</b> and <b>Open/Closed Principle (OCP)</b>,
 * enabling pluggable session storage implementations (e.g. distributed cache vs in-memory maps).</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface PropertyOtpSessionRegistry {

    /**
     * Checks whether an OTP dispatch is permitted under rate-limiting windows.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     * @return true if allowed, false if limit exceeded
     */
    boolean isOtpDispatchAllowed(String callerUuid, String propertyId, String targetMobile);

    /**
     * Atomically reserves an OTP dispatch slot.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     * @return true if reservation succeeded, false if rate limited
     */
    boolean tryReserveOtpDispatchSlot(String callerUuid, String propertyId, String targetMobile);

    /**
     * Releases a reserved OTP dispatch slot upon downstream failure.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     */
    void releaseOtpDispatchSlot(String callerUuid, String propertyId, String targetMobile);

    /**
     * Registers a newly generated OTP challenge in the registry.
     *
     * @param referenceId  tracking reference ID
     * @param propertyId   target municipal property ID
     * @param tenantId     tenant ID
     * @param mobileNumber target mobile number
     * @param callerUuid   requesting citizen UUID
     * @param ttlMs        challenge time-to-live in milliseconds
     * @param maxAttempts  maximum allowed verification retries
     */
    void registerChallenge(String referenceId, String propertyId, String tenantId,
                           String mobileNumber, String callerUuid, long ttlMs, int maxAttempts);

    /**
     * Resolves an active, unexpired challenge matching the provided reference and property parameters.
     *
     * @param referenceId tracking reference ID
     * @param propertyId  municipal property ID
     * @param tenantId    tenant ID
     * @return active {@link UrbanPropertyOtpSessionRegistry.OtpChallenge} if found and valid, null otherwise
     */
    UrbanPropertyOtpSessionRegistry.OtpChallenge resolveActiveChallenge(String referenceId, String propertyId, String tenantId);

    /**
     * Records an incorrect OTP attempt against an active challenge.
     *
     * @param referenceId tracking reference ID
     * @return updated failed attempt count
     */
    int recordFailedAttempt(String referenceId);

    /**
     * Invalidates and cleans up an OTP challenge session.
     *
     * @param referenceId tracking reference ID
     */
    void invalidateChallenge(String referenceId);

    /**
     * Registers a verified property consent token.
     *
     * @param consentToken         generated consent token
     * @param propertyId           municipal property ID
     * @param tenantId             tenant ID
     * @param ownerMobile          verified owner contact
     * @param authorizedCallerUuid authorized citizen UUID
     * @param ttlMs                token validity lifetime in milliseconds
     */
    void registerConsentToken(String consentToken, String propertyId, String tenantId,
                              String ownerMobile, String authorizedCallerUuid, long ttlMs);

    /**
     * Validates whether a property consent token is active and unexpired for the specified property ID.
     *
     * @param propertyId   municipal property ID
     * @param consentToken consent token string
     * @return true if valid and active, false otherwise
     */
    boolean validateConsentToken(String propertyId, String consentToken);

    /**
     * Consumes a single-use consent token, marking it invalid for future operations.
     *
     * @param propertyId   municipal property ID
     * @param consentToken consent token string
     * @param callerUuid   citizen user UUID
     * @param tenantId     tenant ID
     * @return true if successfully verified and consumed, false if invalid or already consumed
     */
    boolean consumeConsentToken(String propertyId, String consentToken, String callerUuid, String tenantId);
}
