package org.upyog.family.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.egov.common.contract.response.ResponseInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.upyog.family.domain.service.property.RuralPropertyService;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertyResponse;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.List;

/**
 * REST controller exposing standalone CRUD and lifecycle deactivation endpoints for citizen rural properties in UPYOG.
 *
 * <p>Available Endpoints (base path {@code /v1/rural-property}):</p>
 * <ul>
 *   <li>{@code POST /_create} - Registers a new rural property declaration for a family member</li>
 *   <li>{@code POST /_update} - Updates existing rural property attributes, co-owners, or documents</li>
 *   <li>{@code POST /_search} - Searches rural properties by citizen UUID, property ID, tenant, or survey number</li>
 *   <li>{@code POST /_delete} - Soft-deletes a rural property by marking its status as {@code INACTIVE}</li>
 * </ul>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Tag(name = "Rural Property Management", description = "Standalone CRUD endpoints for family member rural properties")
@RestController
@RequestMapping("/v1/rural-property")
@Slf4j
public class RuralPropertyController {

    private final RuralPropertyService ruralPropertyService;

    /**
     * Constructs {@link RuralPropertyController} with injected domain service.
     *
     * @param ruralPropertyService domain service orchestrating rural property operations
     */
    @Autowired
    public RuralPropertyController(RuralPropertyService ruralPropertyService) {
        this.ruralPropertyService = ruralPropertyService;
    }

    /**
     * Creates a new rural property declaration for a family member.
     *
     * @param request rural property creation request payload
     * @return response containing created rural property
     */
    @Operation(
            summary = "Create Rural Property",
            description = "Registers a new rural landholding or residential property declaration for a family member with Gram Panchayat, village name, survey number, and optional co-owners."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rural property created successfully",
                    content = @Content(schema = @Schema(implementation = RuralPropertyResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or missing mandatory fields"),
            @ApiResponse(responseCode = "404", description = "Citizen or family record not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/_create")
    public ResponseEntity<RuralPropertyResponse> createRuralProperty(@RequestBody @Valid RuralPropertyRequest request) {
        log.info("[RURAL-PROP-CONTROLLER] Received rural property create request for citizen: {}",
                request != null ? request.resolveUserUuid() : null);

        MemberProperty created = ruralPropertyService.createRuralProperty(request);
        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RuralPropertyResponse(responseInfo, created));
    }

    /**
     * Updates an existing rural property declaration for a family member.
     *
     * @param request rural property update request payload
     * @return response containing updated rural property
     */
    @Operation(
            summary = "Update Rural Property",
            description = "Updates attributes, Gram Panchayat, Khasra survey number, or documents of an existing rural property."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rural property updated successfully",
                    content = @Content(schema = @Schema(implementation = RuralPropertyResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or missing property ID"),
            @ApiResponse(responseCode = "404", description = "Property record not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/_update")
    public ResponseEntity<RuralPropertyResponse> updateRuralProperty(@RequestBody @Valid RuralPropertyRequest request) {
        log.info("[RURAL-PROP-CONTROLLER] Received rural property update request for ID: {}",
                request != null && request.resolveProperty() != null ? request.resolveProperty().getId() : null);

        MemberProperty updated = ruralPropertyService.updateRuralProperty(request);
        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return ResponseEntity.ok(new RuralPropertyResponse(responseInfo, updated));
    }

    /**
     * Searches rural property declarations matching the specified criteria filters.
     *
     * @param criteria query search criteria filters
     * @return response containing list of matching rural property records
     */
    @Operation(
            summary = "Search Rural Properties",
            description = "Retrieves rural property declarations filtered by citizen user UUID, property ID, tenant ID, or land revenue survey number."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search query completed successfully",
                    content = @Content(schema = @Schema(implementation = RuralPropertyResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid search criteria"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/_search")
    public ResponseEntity<RuralPropertyResponse> searchRuralProperties(@RequestBody @Valid RuralPropertySearchCriteria criteria) {
        log.info("[RURAL-PROP-CONTROLLER] Received rural property search request");
        List<MemberProperty> properties = ruralPropertyService.searchRuralProperties(criteria, criteria != null ? criteria.getRequestInfo() : null);
        ResponseInfo responseInfo = ResponseInfo.builder().status(FamilyConstants.STATUS_SUCCESS).build();
        return ResponseEntity.ok(RuralPropertyResponse.builder()
                .responseInfo(responseInfo)
                .properties(properties)
                .totalCount(properties.size())
                .build());
    }

    /**
     * Deactivates / soft-deletes a rural property declaration.
     *
     * @param request rural property delete request payload containing target property ID
     * @return response containing deactivated rural property with INACTIVE status
     */
    @Operation(
            summary = "Delete / Deactivate Rural Property",
            description = "Soft-deletes a rural property declaration by marking its status as INACTIVE while preserving historical audit logs."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rural property deactivated successfully",
                    content = @Content(schema = @Schema(implementation = RuralPropertyResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or missing property ID"),
            @ApiResponse(responseCode = "404", description = "Property record not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/_delete")
    public ResponseEntity<RuralPropertyResponse> deleteRuralProperty(@RequestBody @Valid RuralPropertyRequest request) {
        log.info("[RURAL-PROP-CONTROLLER] Received rural property delete request");
        MemberProperty deleted = ruralPropertyService.deleteRuralProperty(request);
        ResponseInfo responseInfo = ResponseInfo.builder().status("SUCCESS").build();
        return ResponseEntity.ok(new RuralPropertyResponse(responseInfo, deleted));
    }
}
