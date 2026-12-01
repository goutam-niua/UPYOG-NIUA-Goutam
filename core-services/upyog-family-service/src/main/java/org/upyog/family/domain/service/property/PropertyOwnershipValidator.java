package org.upyog.family.domain.service.property;

import org.egov.common.contract.request.RequestInfo;
import org.upyog.family.web.contract.property.UrbanPropertyInfo;

import java.util.List;
import java.util.Map;

/**
 * Domain contract governing municipal property ownership validation, linking capacity, and target recipient resolution.
 *
 * <p>Enforces the <b>Dependency Inversion Principle (DIP)</b> by allowing high-level services to rely on an abstraction
 * rather than a concrete ownership validator.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public interface PropertyOwnershipValidator {

    /**
     * Determines whether a municipal property is eligible for linking based on its ownership category and active links.
     *
     * @param ownershipCategory ownership classification from property-services (e.g. {@code INDIVIDUAL.SINGLEOWNER})
     * @param totalOwners       total registered owners in Property Tax records
     * @param linkedCount       count of family member profiles currently linked to this property
     * @return true if property can still accept linking, false if fully linked
     */
    boolean isEligibleForLinking(String ownershipCategory, int totalOwners, int linkedCount);

    /**
     * Enforces ownership capacity constraints and resolves the target owner mobile number
     * designated to receive the linking OTP.
     *
     * @param property              property details fetched from Property Tax service
     * @param linkedMembers         active family member linkages found in the database
     * @param callerUuid            UUID of the calling citizen initiating the linking request
     * @param requestedMobileNumber optional explicit owner mobile number specified in request
     * @param requestInfo           request context envelope
     * @return resolved destination owner mobile number
     */
    String validateAndResolveTargetOwnerMobile(UrbanPropertyInfo property,
                                              List<Map<String, Object>> linkedMembers,
                                              String callerUuid,
                                              String requestedMobileNumber,
                                              RequestInfo requestInfo);
}
