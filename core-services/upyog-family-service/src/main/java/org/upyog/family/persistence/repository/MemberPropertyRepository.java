package org.upyog.family.persistence.repository;

import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data access abstraction interface for family member property operations in UPYOG.
 *
 * <p>Supports checking active municipal property linkages, standalone rural property searches,
 * and property lookup queries.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface MemberPropertyRepository {

    /**
     * Finds active linked family members for a given urban municipal property assessment ID.
     *
     * @param tenantId        tenant identifier representing city / ULB
     * @param upyogPropertyId municipal property assessment identifier
     * @return list of active linkage attribute maps containing {@code user_uuid}, {@code member_id}, {@code family_id}
     */
    List<Map<String, Object>> findActiveLinkedMembersForUrbanProperty(String tenantId, String upyogPropertyId);

    /**
     * Searches rural property records matching the specified criteria.
     *
     * @param criteria search filter criteria
     * @return list of matching {@link MemberProperty} records
     */
    List<MemberProperty> searchRuralProperties(RuralPropertySearchCriteria criteria);

    /**
     * Finds an individual property record by its primary key ID and tenant ID.
     *
     * @param propertyRecordId unique property record ID (UUID)
     * @param tenantId         tenant identifier
     * @return Optional containing the property record if found, or empty otherwise
     */
    Optional<MemberProperty> findPropertyById(String propertyRecordId, String tenantId);

    /**
     * Finds existing rural property ID for natural key deduplication by citizen UUID and Khasra survey number.
     *
     * @param userUuid     citizen user UUID
     * @param surveyNumber land revenue survey number
     * @return existing property record ID if found, null otherwise
     */
    String findRuralPropertyId(String userUuid, String surveyNumber);

    /**
     * Finds existing rural property ID for natural key deduplication by citizen UUID and business property ID.
     *
     * @param userUuid   citizen user UUID
     * @param propertyId business property ID
     * @return existing property record ID if found, null otherwise
     */
    String findRuralPropertyIdByPropertyId(String userUuid, String propertyId);
}
