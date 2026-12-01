package org.upyog.family.web.controller;

import org.egov.common.contract.request.RequestInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.upyog.family.domain.service.property.RuralPropertyService;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertyResponse;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests verifying HTTP request handling, response serialization, and service delegation in {@link RuralPropertyController}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public class RuralPropertyControllerTest {

    /**
     * Mocked domain service handling rural property operations.
     */
    private RuralPropertyService ruralPropertyService;

    /**
     * Controller under test.
     */
    private RuralPropertyController controller;

    /**
     * Sample test property identifier.
     */
    private static final String TEST_PROPERTY_ID = "prop-rural-001";

    /**
     * Sample test citizen UUID.
     */
    private static final String TEST_USER_UUID = "citizen-uuid-001";

    /**
     * Sets up mock dependencies before each test case.
     */
    @BeforeEach
    public void setUp() {
        ruralPropertyService = mock(RuralPropertyService.class);
        controller = new RuralPropertyController(ruralPropertyService);
    }

    /**
     * Verifies that POST /v1/rural-property/_create returns HTTP 201 CREATED when property is created successfully.
     */
    @Test
    @DisplayName("Should return HTTP 201 CREATED when rural property is created successfully")
    public void testCreateRuralProperty_ReturnsCreated() {
        MemberProperty createdProperty = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .status(FamilyConstants.STATUS_ACTIVE)
                .ruralPropertyDetail(RuralPropertyDetail.builder()
                        .gramPanchayat("Rampur")
                        .villageName("Fatehpur")
                        .build())
                .build();

        when(ruralPropertyService.createRuralProperty(any(RuralPropertyRequest.class))).thenReturn(createdProperty);

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(new RequestInfo())
                .userUuid(TEST_USER_UUID)
                .tenantId("pb.amritsar")
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .ruralPropertyDetail(RuralPropertyDetail.builder()
                        .gramPanchayat("Rampur")
                        .villageName("Fatehpur")
                        .build())
                .build();

        ResponseEntity<RuralPropertyResponse> response = controller.createRuralProperty(request);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getProperties().size());
        assertEquals(TEST_PROPERTY_ID, response.getBody().getProperties().get(0).getId());
        assertEquals(FamilyConstants.STATUS_SUCCESS, response.getBody().getResponseInfo().getStatus());
        verify(ruralPropertyService, times(1)).createRuralProperty(any(RuralPropertyRequest.class));
    }

    /**
     * Verifies that POST /v1/rural-property/_update returns HTTP 200 OK when property is updated successfully.
     */
    @Test
    @DisplayName("Should return HTTP 200 OK when rural property is updated successfully")
    public void testUpdateRuralProperty_ReturnsOk() {
        MemberProperty updatedProperty = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .status(FamilyConstants.STATUS_ACTIVE)
                .build();

        when(ruralPropertyService.updateRuralProperty(any(RuralPropertyRequest.class))).thenReturn(updatedProperty);

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(new RequestInfo())
                .propertyId(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .tenantId("pb.amritsar")
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .build();

        ResponseEntity<RuralPropertyResponse> response = controller.updateRuralProperty(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getProperties().size());
        verify(ruralPropertyService, times(1)).updateRuralProperty(any(RuralPropertyRequest.class));
    }

    /**
     * Verifies that POST /v1/rural-property/_search returns HTTP 200 OK with found property records.
     */
    @Test
    @DisplayName("Should return HTTP 200 OK with property list when search criteria matches")
    public void testSearchRuralProperties_ReturnsOk() {
        MemberProperty foundProperty = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .status(FamilyConstants.STATUS_ACTIVE)
                .build();

        when(ruralPropertyService.searchRuralProperties(any(RuralPropertySearchCriteria.class), any()))
                .thenReturn(Collections.singletonList(foundProperty));

        RuralPropertySearchCriteria criteria = RuralPropertySearchCriteria.builder()
                .userUuid(TEST_USER_UUID)
                .tenantId("pb.amritsar")
                .build();

        ResponseEntity<RuralPropertyResponse> response = controller.searchRuralProperties(criteria);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getProperties().size());
        verify(ruralPropertyService, times(1)).searchRuralProperties(any(RuralPropertySearchCriteria.class), any());
    }

    /**
     * Verifies that POST /v1/rural-property/_delete returns HTTP 200 OK with deactivated property record.
     */
    @Test
    @DisplayName("Should return HTTP 200 OK with INACTIVE status when property is deleted")
    public void testDeleteRuralProperty_ReturnsOk() {
        MemberProperty deletedProperty = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .status(FamilyConstants.STATUS_INACTIVE)
                .build();

        when(ruralPropertyService.deleteRuralProperty(any(RuralPropertyRequest.class))).thenReturn(deletedProperty);

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(new RequestInfo())
                .propertyId(TEST_PROPERTY_ID)
                .userUuid(TEST_USER_UUID)
                .tenantId("pb.amritsar")
                .localityType(FamilyConstants.LOCALITY_TYPE_RURAL)
                .ownershipType(FamilyConstants.OWNERSHIP_TYPE_INDIVIDUAL)
                .build();

        ResponseEntity<RuralPropertyResponse> response = controller.deleteRuralProperty(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(FamilyConstants.STATUS_INACTIVE, response.getBody().getProperties().get(0).getStatus());
        verify(ruralPropertyService, times(1)).deleteRuralProperty(any(RuralPropertyRequest.class));
    }
}
