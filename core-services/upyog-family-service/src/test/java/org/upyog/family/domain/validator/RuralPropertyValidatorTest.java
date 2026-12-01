package org.upyog.family.domain.validator;

import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.request.User;
import org.egov.tracer.model.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests verifying business invariants and validation rules in {@link RuralPropertyValidator}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public class RuralPropertyValidatorTest {

    /**
     * Validator under test.
     */
    private RuralPropertyValidator validator;

    /**
     * Test tenant identifier.
     */
    private static final String TEST_TENANT_ID = "pb.amritsar";

    /**
     * Test citizen caller UUID.
     */
    private static final String TEST_USER_UUID = "citizen-uuid-001";

    /**
     * Initializes the validator before each test.
     */
    @BeforeEach
    public void setUp() {
        validator = new RuralPropertyValidator();
    }

    /**
     * Creates a populated {@link RequestInfo} with authenticated caller user context.
     *
     * @return test RequestInfo envelope
     */
    private RequestInfo createTestRequestInfo() {
        return RequestInfo.builder()
                .userInfo(User.builder().uuid(TEST_USER_UUID).build())
                .build();
    }

    /**
     * Verifies that request without RequestInfo or user UUID throws CALLER_AUTHENTICATION_REQUIRED.
     */
    @Test
    @DisplayName("Should throw CALLER_AUTHENTICATION_REQUIRED when RequestInfo or caller UUID is missing")
    public void testValidateCreate_MissingRequestInfo_ThrowsException() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .tenantId(TEST_TENANT_ID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .ruralPropertyDetail(RuralPropertyDetail.builder()
                        .gramPanchayat("Rampur")
                        .villageName("Fatehpur")
                        .build())
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> validator.validateCreate(request));
        assertEquals(FamilyConstants.ERROR_CALLER_AUTHENTICATION_REQUIRED, ex.getCode());
    }

    /**
     * Verifies valid create request passes validation without throwing exceptions.
     */
    @Test
    @DisplayName("Should pass validation when rural property creation request contains all mandatory fields")
    public void testValidateCreate_Valid() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .tenantId(TEST_TENANT_ID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .ruralPropertyDetail(RuralPropertyDetail.builder()
                        .gramPanchayat("Rampur")
                        .villageName("Fatehpur")
                        .build())
                .build();

        assertDoesNotThrow(() -> validator.validateCreate(request));
    }

    /**
     * Verifies that create request with missing Gram Panchayat throws RURAL_PROPERTY_MANDATORY_FIELDS exception.
     */
    @Test
    @DisplayName("Should throw RURAL_PROPERTY_MANDATORY_FIELDS when gram panchayat is missing")
    public void testValidateCreate_MissingGramPanchayat_ThrowsException() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .tenantId(TEST_TENANT_ID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .ruralPropertyDetail(RuralPropertyDetail.builder()
                        .villageName("Fatehpur")
                        .build())
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> validator.validateCreate(request));
        assertEquals(FamilyConstants.ERROR_RURAL_PROPERTY_MANDATORY_FIELDS, ex.getCode());
    }

    /**
     * Verifies that update request with property ID passes validation.
     */
    @Test
    @DisplayName("Should pass validation when update request has property ID and tenant ID")
    public void testValidateUpdate_Valid() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .tenantId(TEST_TENANT_ID)
                .propertyId("PROP-101")
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .build();

        assertDoesNotThrow(() -> validator.validateUpdate(request));
    }

    /**
     * Verifies that update request without property ID throws PROPERTY_ID_MANDATORY exception.
     */
    @Test
    @DisplayName("Should throw PROPERTY_ID_MANDATORY when propertyId is blank on update")
    public void testValidateUpdate_MissingPropertyId_ThrowsException() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .tenantId(TEST_TENANT_ID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .property(MemberProperty.builder().tenantId(TEST_TENANT_ID).build())
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> validator.validateUpdate(request));
        assertEquals(FamilyConstants.ERROR_PROPERTY_ID_MANDATORY, ex.getCode());
    }

    /**
     * Verifies that delete request without property ID throws INVALID_DELETE_REQUEST exception.
     */
    @Test
    @DisplayName("Should throw INVALID_DELETE_REQUEST when propertyId is blank on delete")
    public void testValidateDelete_MissingPropertyId_ThrowsException() {
        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .tenantId(TEST_TENANT_ID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .property(MemberProperty.builder().tenantId(TEST_TENANT_ID).build())
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> validator.validateDelete(request));
        assertEquals(FamilyConstants.ERROR_INVALID_DELETE_REQUEST, ex.getCode());
    }

    /**
     * Verifies that empty search criteria throws INVALID_SEARCH_CRITERIA exception.
     */
    @Test
    @DisplayName("Should throw INVALID_SEARCH_CRITERIA when search criteria is empty")
    public void testValidateSearch_Empty_ThrowsException() {
        RuralPropertySearchCriteria criteria = RuralPropertySearchCriteria.builder().build();

        CustomException ex = assertThrows(CustomException.class, () -> validator.validateSearch(criteria));
        assertEquals(FamilyConstants.ERROR_INVALID_SEARCH_CRITERIA, ex.getCode());
    }
}
