package org.upyog.family.domain.service.property;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.upyog.family.util.MaskUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe session registry for managing Urban Property OTP challenges, rate-limiting,
 * and verified property consent tokens using in-memory concurrent state maps.
 *
 * <p>Implements {@link PropertyOtpSessionRegistry} in adherence to the <b>Dependency Inversion Principle (DIP)</b>.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Component
@Slf4j
public class UrbanPropertyOtpSessionRegistry implements PropertyOtpSessionRegistry {

    private final Map<String, OtpChallenge> activeChallenges = new ConcurrentHashMap<>();
    private final Map<String, VerifiedPropertyConsent> verifiedConsents = new ConcurrentHashMap<>();
    private final Map<String, List<Long>> localOtpSendTimestamps = new ConcurrentHashMap<>();

    private static final int MAX_OTP_SENDS_PER_WINDOW = 3;
    private static final long RATE_LIMIT_WINDOW_MS = 600000L; // 10 minutes

    /**
     * Default constructor initializing in-memory session registry.
     */
    public UrbanPropertyOtpSessionRegistry() {
    }

    /**
     * Represents an active OTP challenge issued for municipal property linking verification.
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OtpChallenge implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * Unique tracking reference identifier.
         */
        private String referenceId;

        /**
         * Target municipal property identifier.
         */
        private String propertyId;

        /**
         * Municipal tenant identifier.
         */
        private String tenantId;

        /**
         * Target property owner mobile number.
         */
        private String mobileNumber;

        /**
         * Citizen UUID initiating the verification challenge.
         */
        private String callerUuid;

        /**
         * Epoch expiration timestamp in milliseconds.
         */
        private long expiresAt;

        /**
         * Maximum allowed incorrect verification attempts.
         */
        private int maxAttempts;

        /**
         * Current failed verification attempt counter.
         */
        @Builder.Default
        private AtomicInteger failedAttempts = new AtomicInteger(0);

        /**
         * Jackson deserialization constructor.
         *
         * @param referenceId tracking reference
         * @param propertyId  target property
         * @param tenantId    municipal tenant
         * @param mobileNumber target mobile
         * @param callerUuid   requesting citizen
         * @param expiresAt    expiry timestamp
         * @param maxAttempts  maximum retry attempts
         */
        @JsonCreator
        public OtpChallenge(
                @JsonProperty("referenceId") String referenceId,
                @JsonProperty("propertyId") String propertyId,
                @JsonProperty("tenantId") String tenantId,
                @JsonProperty("mobileNumber") String mobileNumber,
                @JsonProperty("callerUuid") String callerUuid,
                @JsonProperty("expiresAt") long expiresAt,
                @JsonProperty("maxAttempts") int maxAttempts) {
            this.referenceId = referenceId;
            this.propertyId = propertyId;
            this.tenantId = tenantId;
            this.mobileNumber = mobileNumber;
            this.callerUuid = callerUuid;
            this.expiresAt = expiresAt;
            this.maxAttempts = maxAttempts;
            this.failedAttempts = new AtomicInteger(0);
        }

        /**
         * Determines whether this challenge has expired.
         *
         * @return true if current time exceeds expiration timestamp
         */
        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }

        /**
         * Determines whether allowed attempts have been exhausted.
         *
         * @return true if failed attempts reach or exceed maximum limit
         */
        public boolean isExhausted() {
            return failedAttempts.get() >= maxAttempts;
        }
    }

    /**
     * Represents a verified property consent token proving ownership authorization.
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VerifiedPropertyConsent implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * Verified consent token string.
         */
        private String consentToken;

        /**
         * Target municipal property identifier.
         */
        private String propertyId;

        /**
         * Municipal tenant identifier.
         */
        private String tenantId;

        /**
         * Verified property owner mobile number.
         */
        private String ownerMobile;

        /**
         * Citizen UUID authorized to link this property.
         */
        private String authorizedCallerUuid;

        /**
         * Expiration timestamp in milliseconds.
         */
        private long expiresAt;

        /**
         * Flag indicating whether this token has already been consumed.
         */
        private boolean consumed;

        /**
         * Determines whether this consent token is currently valid and unexpired.
         *
         * @return true if unconsumed and unexpired
         */
        public boolean isValid() {
            return !consumed && System.currentTimeMillis() <= expiresAt;
        }
    }

    /**
     * Checks whether an OTP dispatch is permitted under rate-limiting windows.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     * @return true if allowed, false if limit exceeded
     */
    public boolean isOtpDispatchAllowed(String callerUuid, String propertyId, String targetMobile) {
        String rateKey = StringUtils.isNotBlank(callerUuid) ? "USER:" + callerUuid : "PROP:" + propertyId;
        long now = System.currentTimeMillis();

        List<Long> timestamps = localOtpSendTimestamps.computeIfAbsent(rateKey, k -> Collections.synchronizedList(new ArrayList<>()));
        synchronized (timestamps) {
            timestamps.removeIf(ts -> now - ts > RATE_LIMIT_WINDOW_MS);
            return timestamps.size() < MAX_OTP_SENDS_PER_WINDOW;
        }
    }

    /**
     * Atomically reserves an OTP dispatch slot.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     * @return true if reservation succeeded, false if rate limited
     */
    public boolean tryReserveOtpDispatchSlot(String callerUuid, String propertyId, String targetMobile) {
        if (!isOtpDispatchAllowed(callerUuid, propertyId, targetMobile)) {
            return false;
        }
        String rateKey = StringUtils.isNotBlank(callerUuid) ? "USER:" + callerUuid : "PROP:" + propertyId;
        long now = System.currentTimeMillis();

        List<Long> timestamps = localOtpSendTimestamps.computeIfAbsent(rateKey, k -> Collections.synchronizedList(new ArrayList<>()));
        synchronized (timestamps) {
            timestamps.add(now);
        }
        return true;
    }

    /**
     * Releases a reserved OTP dispatch slot upon downstream failure.
     *
     * @param callerUuid   citizen user UUID
     * @param propertyId   municipal property ID
     * @param targetMobile destination owner mobile number
     */
    public void releaseOtpDispatchSlot(String callerUuid, String propertyId, String targetMobile) {
        String rateKey = StringUtils.isNotBlank(callerUuid) ? "USER:" + callerUuid : "PROP:" + propertyId;
        List<Long> timestamps = localOtpSendTimestamps.get(rateKey);
        if (timestamps != null) {
            synchronized (timestamps) {
                if (!timestamps.isEmpty()) {
                    timestamps.remove(timestamps.size() - 1);
                }
            }
        }
    }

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
    public void registerChallenge(String referenceId, String propertyId, String tenantId,
                                  String mobileNumber, String callerUuid, long ttlMs, int maxAttempts) {
        long expiresAt = System.currentTimeMillis() + ttlMs;
        OtpChallenge challenge = OtpChallenge.builder()
                .referenceId(referenceId)
                .propertyId(propertyId)
                .tenantId(tenantId)
                .mobileNumber(mobileNumber)
                .callerUuid(callerUuid)
                .expiresAt(expiresAt)
                .maxAttempts(maxAttempts)
                .build();

        activeChallenges.put(referenceId, challenge);

        log.debug("[PROP-SESSION-REGISTRY] Registered challenge: ref={}, prop={}, expiresAt={}",
                MaskUtils.maskIdentifier(referenceId), propertyId, expiresAt);
    }

    /**
     * Resolves an active, unexpired challenge matching the provided reference and property parameters.
     *
     * @param referenceId tracking reference ID
     * @param propertyId  municipal property ID
     * @param tenantId    tenant ID
     * @return active {@link OtpChallenge} if found and valid, null otherwise
     */
    public OtpChallenge resolveActiveChallenge(String referenceId, String propertyId, String tenantId) {
        OtpChallenge challenge = activeChallenges.get(referenceId);
        if (challenge == null) {
            return null;
        }

        if (challenge.isExpired() || challenge.isExhausted()) {
            invalidateChallenge(referenceId);
            return null;
        }

        if (StringUtils.isNotBlank(propertyId) && !propertyId.equalsIgnoreCase(challenge.getPropertyId())) {
            log.warn("[PROP-SESSION-REGISTRY] Property mismatch on challenge: expected={}, actual={}",
                    challenge.getPropertyId(), propertyId);
            return null;
        }

        return challenge;
    }

    /**
     * Records an incorrect OTP attempt against an active challenge.
     *
     * @param referenceId tracking reference ID
     * @return updated failed attempt count
     */
    public int recordFailedAttempt(String referenceId) {
        OtpChallenge challenge = activeChallenges.get(referenceId);
        if (challenge != null) {
            int attempts = challenge.getFailedAttempts().incrementAndGet();
            if (challenge.isExhausted()) {
                invalidateChallenge(referenceId);
            }
            return attempts;
        }
        return 0;
    }

    /**
     * Invalidates and cleans up an OTP challenge session.
     *
     * @param referenceId tracking reference ID
     */
    public void invalidateChallenge(String referenceId) {
        activeChallenges.remove(referenceId);
    }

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
    public void registerConsentToken(String consentToken, String propertyId, String tenantId,
                                    String ownerMobile, String authorizedCallerUuid, long ttlMs) {
        long expiresAt = System.currentTimeMillis() + ttlMs;
        VerifiedPropertyConsent consent = VerifiedPropertyConsent.builder()
                .consentToken(consentToken)
                .propertyId(propertyId)
                .tenantId(tenantId)
                .ownerMobile(ownerMobile)
                .authorizedCallerUuid(authorizedCallerUuid)
                .expiresAt(expiresAt)
                .consumed(false)
                .build();

        verifiedConsents.put(consentToken, consent);
    }

    /**
     * Validates whether a property consent token is active and unexpired for the specified property ID.
     *
     * @param propertyId   municipal property ID
     * @param consentToken consent token string
     * @return true if valid and active, false otherwise
     */
    public boolean validateConsentToken(String propertyId, String consentToken) {
        if (StringUtils.isBlank(propertyId) || StringUtils.isBlank(consentToken)) {
            return false;
        }

        VerifiedPropertyConsent consent = verifiedConsents.get(consentToken);
        if (consent == null) {
            return false;
        }

        return consent.isValid() && propertyId.equalsIgnoreCase(consent.getPropertyId());
    }

    /**
     * Consumes a single-use consent token, marking it invalid for future operations.
     *
     * @param propertyId   municipal property ID
     * @param consentToken consent token string
     * @param callerUuid   citizen user UUID
     * @param tenantId     tenant ID
     * @return true if successfully verified and consumed, false if invalid or already consumed
     */
    public boolean consumeConsentToken(String propertyId, String consentToken, String callerUuid, String tenantId) {
        if (StringUtils.isBlank(propertyId) || StringUtils.isBlank(consentToken)) {
            return false;
        }

        VerifiedPropertyConsent consent = verifiedConsents.get(consentToken);
        if (consent == null || !consent.isValid() || !propertyId.equalsIgnoreCase(consent.getPropertyId())) {
            return false;
        }

        consent.setConsumed(true);
        verifiedConsents.remove(consentToken);

        return true;
    }
}
