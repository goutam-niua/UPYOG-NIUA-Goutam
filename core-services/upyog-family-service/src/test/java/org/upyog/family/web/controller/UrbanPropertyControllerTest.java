package org.upyog.family.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.upyog.family.domain.service.property.UrbanPropertyService;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateRequest;
import org.upyog.family.web.contract.property.UrbanPropertyConsentValidateResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpResponse;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyRequest;
import org.upyog.family.web.contract.property.UrbanPropertyOtpVerifyResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests validating REST endpoints and response encapsulation in {@link UrbanPropertyController}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public class UrbanPropertyControllerTest {

    /**
     * Mocked domain service handling urban property linking and OTP operations.
     */
    private UrbanPropertyService urbanPropertyService;

    /**
     * Controller under test.
     */
    private UrbanPropertyController controller;

    /**
     * Sets up mock dependencies before each test case.
     */
    @BeforeEach
    public void setUp() {
        urbanPropertyService = mock(UrbanPropertyService.class);
        controller = new UrbanPropertyController(urbanPropertyService);
    }

    /**
     * Verifies that POST /v1/urban-property/otp/_send successfully returns HTTP 200 with OTP reference details.
     */
    @Test
    @DisplayName("Should return HTTP 200 with reference ID when sending property OTP")
    public void testSendUrbanPropertyOtp() {
        UrbanPropertyOtpResponse mockResponse = UrbanPropertyOtpResponse.builder()
                .referenceId("REF-12345")
                .propertyId("PT-1001")
                .maskedMobileNumber("98******10")
                .build();
        when(urbanPropertyService.sendUrbanPropertyOtp(any(UrbanPropertyOtpRequest.class))).thenReturn(mockResponse);

        UrbanPropertyOtpRequest request = UrbanPropertyOtpRequest.builder()
                .tenantId("pb.amritsar")
                .propertyId("PT-1001")
                .build();

        ResponseEntity<UrbanPropertyOtpResponse> entity = controller.sendUrbanPropertyOtp(request);

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertEquals("REF-12345", entity.getBody().getReferenceId());
        assertEquals("PT-1001", entity.getBody().getPropertyId());
        verify(urbanPropertyService, times(1)).sendUrbanPropertyOtp(any(UrbanPropertyOtpRequest.class));
    }

    /**
     * Verifies that POST /v1/urban-property/otp/_verify returns HTTP 200 with consent token on valid OTP.
     */
    @Test
    @DisplayName("Should return HTTP 200 with consent token when verifying valid OTP")
    public void testVerifyUrbanPropertyOtp() {
        UrbanPropertyOtpVerifyResponse mockResponse = UrbanPropertyOtpVerifyResponse.builder()
                .verified(true)
                .propertyConsentToken("CONSENT-TOKEN-999")
                .propertyId("PT-1001")
                .build();
        when(urbanPropertyService.verifyUrbanPropertyOtp(any(UrbanPropertyOtpVerifyRequest.class))).thenReturn(mockResponse);

        UrbanPropertyOtpVerifyRequest request = UrbanPropertyOtpVerifyRequest.builder()
                .tenantId("pb.amritsar")
                .propertyId("PT-1001")
                .referenceId("REF-12345")
                .otp("123456")
                .build();

        ResponseEntity<UrbanPropertyOtpVerifyResponse> entity = controller.verifyUrbanPropertyOtp(request);

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertTrue(entity.getBody().getVerified());
        assertEquals("CONSENT-TOKEN-999", entity.getBody().getPropertyConsentToken());
        verify(urbanPropertyService, times(1)).verifyUrbanPropertyOtp(any(UrbanPropertyOtpVerifyRequest.class));
    }

    /**
     * Verifies that POST /v1/urban-property/consent/_validate returns HTTP 200 with token verification status.
     */
    @Test
    @DisplayName("Should return HTTP 200 with valid boolean status when validating consent token")
    public void testValidateConsentToken() {
        UrbanPropertyConsentValidateResponse mockResponse = UrbanPropertyConsentValidateResponse.builder()
                .valid(true)
                .propertyId("PT-1001")
                .build();
        when(urbanPropertyService.validateConsentToken(any(UrbanPropertyConsentValidateRequest.class))).thenReturn(mockResponse);

        UrbanPropertyConsentValidateRequest request = UrbanPropertyConsentValidateRequest.builder()
                .propertyId("PT-1001")
                .consentToken("CONSENT-TOKEN-999")
                .build();

        ResponseEntity<UrbanPropertyConsentValidateResponse> entity = controller.validateConsentToken(request);

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertTrue(entity.getBody().getValid());
        verify(urbanPropertyService, times(1)).validateConsentToken(any(UrbanPropertyConsentValidateRequest.class));
    }
}
