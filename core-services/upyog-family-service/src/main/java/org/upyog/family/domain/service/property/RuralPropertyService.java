package org.upyog.family.domain.service.property;

import org.egov.common.contract.request.RequestInfo;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.List;

/**
 * Domain service contract governing standalone CRUD and lifecycle operations for rural property assets
 * linked to family members in UPYOG.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface RuralPropertyService {

    /**
     * Creates a new rural property declaration for a family member.
     *
     * @param request rural property creation request payload
     * @return persisted {@link MemberProperty} domain entity with populated IDs and audit timestamps
     */
    MemberProperty createRuralProperty(RuralPropertyRequest request);

    /**
     * Updates an existing rural property declaration for a family member.
     *
     * @param request rural property update request payload
     * @return updated {@link MemberProperty} domain entity
     */
    MemberProperty updateRuralProperty(RuralPropertyRequest request);

    /**
     * Searches rural property assets matching the specified criteria.
     *
     * @param criteria    query criteria filters
     * @param requestInfo standard UPYOG request context envelope
     * @return list of matching {@link MemberProperty} entities
     */
    List<MemberProperty> searchRuralProperties(RuralPropertySearchCriteria criteria, RequestInfo requestInfo);

    /**
     * Deactivates / soft-deletes a rural property by setting its status to {@code INACTIVE}.
     *
     * @param request rural property delete/deactivation request payload
     * @return deactivated {@link MemberProperty} entity with {@code INACTIVE} status
     */
    MemberProperty deleteRuralProperty(RuralPropertyRequest request);

    /**
     * Direct deactivation helper method marking a rural property as {@code INACTIVE}.
     *
     * @param propertyId  property record primary key ID
     * @param tenantId    tenant identifier
     * @param requestInfo standard UPYOG request context envelope
     * @return deactivated {@link MemberProperty} entity
     */
    MemberProperty deactivateRuralProperty(String propertyId, String tenantId, RequestInfo requestInfo);
}
