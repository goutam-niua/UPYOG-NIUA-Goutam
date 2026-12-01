package org.upyog.family.domain.validator;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egov.tracer.model.CustomException;
import org.springframework.stereotype.Component;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

/**
 * Domain validator enforcing validation rules and constraints for rural property requests.
 *
 * <p>Enforces the <b>Single Responsibility Principle (SRP)</b> by isolating rural property validation
 * logic from business orchestration and persistence dispatching.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Component
@Slf4j
public class RuralPropertyValidator {

    /**
     * Default constructor for {@link RuralPropertyValidator}.
     */
    public RuralPropertyValidator() {
    }

    /**
     * Validates request parameters and attributes for creating a new rural property declaration.
     *
     * @param request rural property creation request
     * @throws CustomException if mandatory fields or attributes are missing
     */
    public void validateCreate(RuralPropertyRequest request) {
        if (request == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_REQUEST, FamilyConstants.MSG_INVALID_PROPERTY_REQUEST_NULL);
        }
        if (request.getRequestInfo() == null || request.getRequestInfo().getUserInfo() == null
                || StringUtils.isBlank(request.getRequestInfo().getUserInfo().getUuid())) {
            throw new CustomException(FamilyConstants.ERROR_CALLER_AUTHENTICATION_REQUIRED, FamilyConstants.MSG_CALLER_AUTHENTICATION_REQUIRED);
        }
        MemberProperty prop = request.resolveProperty();
        if (prop == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_REQUEST, FamilyConstants.MSG_INVALID_PROPERTY_DETAILS_NULL);
        }
        String tenantId = prop.getTenantId();
        RuralPropertyDetail rural = prop.getRuralPropertyDetail();
        if (rural == null || StringUtils.isBlank(rural.getGramPanchayat()) || StringUtils.isBlank(rural.getVillageName())
                || StringUtils.isBlank(tenantId)) {
            throw new CustomException(FamilyConstants.ERROR_RURAL_PROPERTY_MANDATORY_FIELDS,
                    FamilyConstants.MSG_RURAL_PROPERTY_MANDATORY_FIELDS);
        }
    }

    /**
     * Validates request parameters for updating an existing rural property declaration.
     *
     * @param request rural property update request
     * @throws CustomException if request or target property ID is missing
     */
    public void validateUpdate(RuralPropertyRequest request) {
        if (request == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_REQUEST, FamilyConstants.MSG_INVALID_PROPERTY_REQUEST_NULL);
        }
        if (request.getRequestInfo() == null || request.getRequestInfo().getUserInfo() == null
                || StringUtils.isBlank(request.getRequestInfo().getUserInfo().getUuid())) {
            throw new CustomException(FamilyConstants.ERROR_CALLER_AUTHENTICATION_REQUIRED, FamilyConstants.MSG_CALLER_AUTHENTICATION_REQUIRED);
        }
        MemberProperty prop = request.resolveProperty();
        if (prop == null || StringUtils.isBlank(prop.getId())) {
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_ID_MANDATORY, FamilyConstants.MSG_PROPERTY_ID_MANDATORY_UPDATE);
        }
        if (StringUtils.isBlank(prop.getTenantId())) {
            throw new CustomException(FamilyConstants.ERROR_TENANT_ID_MANDATORY, FamilyConstants.MSG_TENANT_ID_MANDATORY_UPDATE);
        }
    }

    /**
     * Validates request parameters for deactivating or deleting a rural property declaration.
     *
     * @param request rural property delete request
     * @throws CustomException if property ID is missing
     */
    public void validateDelete(RuralPropertyRequest request) {
        if (request == null) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_REQUEST, FamilyConstants.MSG_INVALID_PROPERTY_REQUEST_NULL);
        }
        if (request.getRequestInfo() == null || request.getRequestInfo().getUserInfo() == null
                || StringUtils.isBlank(request.getRequestInfo().getUserInfo().getUuid())) {
            throw new CustomException(FamilyConstants.ERROR_CALLER_AUTHENTICATION_REQUIRED, FamilyConstants.MSG_CALLER_AUTHENTICATION_REQUIRED);
        }
        MemberProperty prop = request.resolveProperty();
        if (prop == null || StringUtils.isBlank(prop.getId())) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_DELETE_REQUEST, FamilyConstants.MSG_PROPERTY_ID_MANDATORY_DELETE);
        }
        if (StringUtils.isBlank(prop.getTenantId())) {
            throw new CustomException(FamilyConstants.ERROR_TENANT_ID_MANDATORY, FamilyConstants.MSG_TENANT_ID_MANDATORY_DELETE);
        }
    }

    /**
     * Validates rural property search criteria.
     *
     * @param criteria rural property search criteria
     * @throws CustomException if criteria is null or empty
     */
    public void validateSearch(RuralPropertySearchCriteria criteria) {
        if (criteria == null || criteria.isEmpty()) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_SEARCH_CRITERIA, FamilyConstants.MSG_INVALID_SEARCH_CRITERIA);
        }
        if (StringUtils.isBlank(criteria.resolve().getTenantId())) {
            throw new CustomException(FamilyConstants.ERROR_TENANT_ID_MANDATORY, FamilyConstants.MSG_TENANT_ID_MANDATORY_SEARCH);
        }
    }
}
