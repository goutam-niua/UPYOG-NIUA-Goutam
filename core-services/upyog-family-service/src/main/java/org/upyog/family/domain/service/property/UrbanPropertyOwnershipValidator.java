package org.upyog.family.domain.service.property;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;
import org.egov.tracer.model.CustomException;
import org.springframework.stereotype.Component;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.MaskUtils;
import org.upyog.family.web.contract.property.UrbanPropertyInfo;
import org.upyog.family.web.contract.property.UrbanPropertyOwnerInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validator enforcing ownership rules, linking eligibility, caller capacity,
 * and resolving destination owner contact for urban property linking workflows.
 *
 * <p>Strictly adheres to the <b>Single Responsibility Principle (SRP)</b> by isolating
 * ownership verification logic from OTP delivery and transaction persistence concerns, and the
 * <b>Dependency Inversion Principle (DIP)</b> by implementing {@link PropertyOwnershipValidator}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Component
@Slf4j
public class UrbanPropertyOwnershipValidator implements PropertyOwnershipValidator {

    /**
     * Default constructor for {@link UrbanPropertyOwnershipValidator}.
     */
    public UrbanPropertyOwnershipValidator() {
    }

    /**
     * Determines whether a property is eligible for linking based on its ownership category and active links.
     *
     * @param ownershipCategory ownership classification from property-services (e.g. {@code INDIVIDUAL.SINGLEOWNER})
     * @param totalOwners       total registered owners in Property Tax records
     * @param linkedCount       count of family member profiles currently linked to this property
     * @return true if property can still accept linking, false if fully linked
     */
    public boolean isEligibleForLinking(String ownershipCategory, int totalOwners, int linkedCount) {
        if (StringUtils.isBlank(ownershipCategory)) {
            throw new CustomException(FamilyConstants.ERROR_OWNERSHIP_CATEGORY_MANDATORY, FamilyConstants.MSG_OWNERSHIP_CATEGORY_MANDATORY);
        }
        String cat = ownershipCategory.trim().toUpperCase();
        boolean isMultiple = cat.contains(FamilyConstants.OWNERSHIP_KEYWORD_MULTIPLE) || cat.contains(FamilyConstants.OWNERSHIP_KEYWORD_JOINT);
        if (!isMultiple) {
            return linkedCount == 0;
        } else {
            return linkedCount < totalOwners;
        }
    }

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
     * @throws CustomException if validation rules are violated
     */
    public String validateAndResolveTargetOwnerMobile(UrbanPropertyInfo property,
                                                      List<Map<String, Object>> linkedMembers,
                                                      String callerUuid,
                                                      String requestedMobileNumber,
                                                      RequestInfo requestInfo) {
        if (property == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY, FamilyConstants.MSG_INVALID_PROPERTY_INFO);
        }

        List<UrbanPropertyOwnerInfo> owners = property.getOwners();
        if (owners == null || owners.isEmpty()) {
            log.warn("[URBAN-PROPERTY-VALIDATOR] Property {} has no registered owners", property.getPropertyId());
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_HAS_NO_OWNERS, FamilyConstants.MSG_PROPERTY_HAS_NO_OWNERS_PREFIX + property.getPropertyId());
        }

        int totalOwners = owners.size();
        int linkedCount = linkedMembers != null ? linkedMembers.size() : 0;
        String ownershipCat = property.getOwnershipCategory();

        log.info("[URBAN-PROPERTY-VALIDATOR] Validating property {}: category={}, totalOwners={}, linkedCount={}",
                property.getPropertyId(), ownershipCat, totalOwners, linkedCount);

        // Check if property is already fully linked
        if (!isEligibleForLinking(ownershipCat, totalOwners, linkedCount)) {
            log.warn("[URBAN-PROPERTY-VALIDATOR] Property {} already fully linked", property.getPropertyId());
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_ALREADY_LINKED,
                    FamilyConstants.MSG_PROPERTY_ALREADY_LINKED_PREFIX + property.getPropertyId() + FamilyConstants.MSG_PROPERTY_ALREADY_LINKED_SUFFIX);
        }

        // Single Owner Property Flow
        if (totalOwners == 1) {
            UrbanPropertyOwnerInfo singleOwner = owners.get(0);
            if (StringUtils.isBlank(singleOwner.getRawMobileNumber())) {
                log.warn("[URBAN-PROPERTY-VALIDATOR] Single owner {} has no mobile registered in Property Tax",
                        singleOwner.getName());
                throw new CustomException(FamilyConstants.ERROR_OWNER_MOBILE_NOT_REGISTERED,
                        FamilyConstants.MSG_SINGLE_OWNER_NO_MOBILE);
            }
            return singleOwner.getRawMobileNumber().trim();
        }

        // Multiple Owners Flow
        if (StringUtils.isNotBlank(requestedMobileNumber)) {
            String sanitizedRequested = requestedMobileNumber.trim();
            for (UrbanPropertyOwnerInfo owner : owners) {
                if (StringUtils.isNotBlank(owner.getRawMobileNumber())
                        && owner.getRawMobileNumber().trim().equals(sanitizedRequested)) {
                    return owner.getRawMobileNumber().trim();
                }
            }
            log.warn("[URBAN-PROPERTY-VALIDATOR] Requested mobile {} does not match any registered owner for property {}",
                    MaskUtils.maskMobile(requestedMobileNumber), property.getPropertyId());
            throw new CustomException(FamilyConstants.ERROR_OWNER_MOBILE_MISMATCH,
                    FamilyConstants.MSG_OWNER_MOBILE_MISMATCH);
        }

        // Auto-select primary owner or first owner with registered mobile
        for (UrbanPropertyOwnerInfo owner : owners) {
            if (Boolean.TRUE.equals(owner.getIsPrimaryOwner()) && StringUtils.isNotBlank(owner.getRawMobileNumber())) {
                return owner.getRawMobileNumber().trim();
            }
        }

        for (UrbanPropertyOwnerInfo owner : owners) {
            if (StringUtils.isNotBlank(owner.getRawMobileNumber())) {
                return owner.getRawMobileNumber().trim();
            }
        }

        throw new CustomException(FamilyConstants.ERROR_OWNER_MOBILE_NOT_REGISTERED,
                FamilyConstants.MSG_CO_OWNERS_NO_MOBILE);
    }
}
