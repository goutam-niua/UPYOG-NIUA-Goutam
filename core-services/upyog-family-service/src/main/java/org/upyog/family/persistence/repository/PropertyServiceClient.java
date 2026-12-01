package org.upyog.family.persistence.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;
import org.egov.tracer.model.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.MaskUtils;
import org.upyog.family.web.contract.property.UrbanPropertyInfo;
import org.upyog.family.web.contract.property.UrbanPropertyOwnerInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST client communicating with UPYOG Property Tax service (property-services) to fetch
 * municipal property assessment details and registered owners.
 *
 * <p>Enables authenticating citizen declarations against live municipal tax records.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Repository
@Slf4j
public class PropertyServiceClient {

    private final RestTemplate restTemplate;
    private final FamilyConfiguration configuration;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a {@link PropertyServiceClient} with required HTTP template, configuration, and JSON mapper.
     *
     * @param restTemplate Spring RestTemplate for remote HTTP calls
     * @param configuration family configuration providing property service host and search endpoint
     * @param objectMapper Jackson ObjectMapper for parsing property responses
     */
    @Autowired
    public PropertyServiceClient(@Autowired(required = false) RestTemplate restTemplate,
                                 FamilyConfiguration configuration,
                                 @Autowired(required = false) ObjectMapper objectMapper) {
        this.restTemplate = restTemplate != null ? restTemplate : new RestTemplate();
        this.configuration = configuration;
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
    }

    /**
     * Searches for a municipal property by its UPYOG property assessment ID and tenantId.
     *
     * @param tenantId    tenant identifier representing city / ULB
     * @param propertyId  municipal property identifier (e.g. {@code PG-PT-1013-008987})
     * @param requestInfo platform RequestInfo envelope
     * @return populated {@link UrbanPropertyInfo}, or null if not found in property-services
     * @throws CustomException if search parameters are missing or remote service is unreachable
     */
    public UrbanPropertyInfo fetchPropertyById(String tenantId, String propertyId, RequestInfo requestInfo) {
        if (StringUtils.isBlank(tenantId) || StringUtils.isBlank(propertyId)) {
            throw new CustomException(FamilyConstants.ERROR_INVALID_PROPERTY_SEARCH_CRITERIA, FamilyConstants.MSG_INVALID_PROPERTY_SEARCH_CRITERIA);
        }

        String host = configuration.getPropertyServiceHost();
        String endpoint = configuration.getPropertyServiceSearchEndpoint();
        if (StringUtils.isBlank(host) || StringUtils.isBlank(endpoint)) {
            log.error("[PROPERTY-CLIENT] Property service host or endpoint is not configured.");
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_SERVICE_CONFIG_MISSING, FamilyConstants.MSG_PROPERTY_SERVICE_CONFIG_MISSING);
        }

        String url = UriComponentsBuilder.fromHttpUrl(host.endsWith("/") ? host.substring(0, host.length() - 1) + "/" + endpoint.replaceFirst("^/", "") : host + "/" + endpoint.replaceFirst("^/", ""))
                .queryParam(FamilyConstants.PARAM_TENANT_ID, tenantId.trim())
                .queryParam(FamilyConstants.PARAM_PROPERTY_IDS, propertyId.trim())
                .toUriString();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put(FamilyConstants.JSON_KEY_REQUEST_INFO, requestInfo != null ? requestInfo : new RequestInfo());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("[PROPERTY-CLIENT] Fetching property details from URL: {}", url);
            String rawJson = restTemplate.postForObject(url, entity, String.class);
            if (StringUtils.isBlank(rawJson)) {
                log.warn("[PROPERTY-CLIENT] Blank response received from property-services for ID: {}", propertyId);
                return null;
            }

            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode propertiesNode = root.get(FamilyConstants.JSON_KEY_PROPERTIES_PASCAL);
            if (propertiesNode == null || !propertiesNode.isArray() || propertiesNode.isEmpty()) {
                log.warn("[PROPERTY-CLIENT] No properties found for ID: {} in tenant: {}", propertyId, tenantId);
                return null;
            }

            JsonNode propertyNode = propertiesNode.get(0);
            return parsePropertyNode(propertyNode, tenantId);
        } catch (CustomException ce) {
            throw ce;
        } catch (Exception e) {
            log.error("[PROPERTY-CLIENT] Error fetching property from property-services for ID {}: {}", propertyId, e.getMessage());
            throw new CustomException(FamilyConstants.ERROR_PROPERTY_FETCH_FAILED, FamilyConstants.MSG_PROPERTY_FETCH_FAILED_PREFIX + e.getMessage());
        }
    }

    /**
     * Parses the raw JSON representation of a property into a clean {@link UrbanPropertyInfo} aggregate.
     *
     * @param node     Jackson JsonNode containing property attributes
     * @param tenantId tenant identifier
     * @return populated {@link UrbanPropertyInfo}
     */
    private UrbanPropertyInfo parsePropertyNode(JsonNode node, String tenantId) {
        String propId = node.path(FamilyConstants.PROP_JSON_PROPERTY_ID).asText(null);
        String status = node.path(FamilyConstants.JSON_KEY_STATUS).asText(FamilyConstants.STATUS_ACTIVE);
        String propertyType = node.path(FamilyConstants.JSON_KEY_PROPERTY_TYPE).asText(null);
        String ownershipCategory = node.path(FamilyConstants.JSON_KEY_OWNERSHIP_CATEGORY).asText(FamilyConstants.OWNERSHIP_CATEGORY_INDIVIDUAL_SINGLEOWNER);

        // Format address string
        String urbanAddress = null;
        JsonNode addressNode = node.get(FamilyConstants.JSON_KEY_ADDRESS);
        if (addressNode != null) {
            List<String> parts = new ArrayList<>();
            if (addressNode.hasNonNull(FamilyConstants.JSON_KEY_DOOR_NO)) parts.add(addressNode.get(FamilyConstants.JSON_KEY_DOOR_NO).asText());
            if (addressNode.hasNonNull(FamilyConstants.JSON_KEY_BUILDING_NAME)) parts.add(addressNode.get(FamilyConstants.JSON_KEY_BUILDING_NAME).asText());
            if (addressNode.hasNonNull(FamilyConstants.JSON_KEY_STREET)) parts.add(addressNode.get(FamilyConstants.JSON_KEY_STREET).asText());
            if (addressNode.hasNonNull(FamilyConstants.JSON_KEY_LOCALITY) && addressNode.get(FamilyConstants.JSON_KEY_LOCALITY).hasNonNull(FamilyConstants.JSON_KEY_NAME)) {
                parts.add(addressNode.get(FamilyConstants.JSON_KEY_LOCALITY).get(FamilyConstants.JSON_KEY_NAME).asText());
            }
            if (addressNode.hasNonNull(FamilyConstants.JSON_KEY_CITY)) parts.add(addressNode.get(FamilyConstants.JSON_KEY_CITY).asText());
            urbanAddress = String.join(", ", parts);
        }

        // Parse owners
        List<UrbanPropertyOwnerInfo> owners = new ArrayList<>();
        JsonNode ownersNode = node.get(FamilyConstants.JSON_KEY_OWNERS);
        if (ownersNode != null && ownersNode.isArray()) {
            for (JsonNode ownerNode : ownersNode) {
                String ownerStatus = ownerNode.path(FamilyConstants.JSON_KEY_STATUS).asText(FamilyConstants.STATUS_ACTIVE);
                if (!FamilyConstants.STATUS_ACTIVE.equalsIgnoreCase(ownerStatus)) {
                    continue;
                }
                String uuid = ownerNode.path(FamilyConstants.JSON_KEY_UUID).asText(null);
                String name = ownerNode.path(FamilyConstants.JSON_KEY_NAME).asText(null);
                String rawMobile = ownerNode.path(FamilyConstants.JSON_KEY_MOBILE_NUMBER).asText(null);
                String maskedMobile = MaskUtils.maskMobile(rawMobile);
                boolean isPrimary = ownerNode.path(FamilyConstants.JSON_KEY_IS_PRIMARY_OWNER).asBoolean(false);
                Double ownershipPct = ownerNode.hasNonNull(FamilyConstants.JSON_KEY_OWNERSHIP_PERCENTAGE) ? ownerNode.get(FamilyConstants.JSON_KEY_OWNERSHIP_PERCENTAGE).asDouble() : null;

                owners.add(UrbanPropertyOwnerInfo.builder()
                        .uuid(uuid)
                        .name(name)
                        .rawMobileNumber(rawMobile)
                        .maskedMobileNumber(maskedMobile)
                        .isPrimaryOwner(isPrimary)
                        .ownershipPercentage(ownershipPct)
                        .isLinked(false)
                        .build());
            }
        }

        return UrbanPropertyInfo.builder()
                .propertyId(propId)
                .tenantId(tenantId)
                .status(status)
                .propertyType(propertyType)
                .ownershipCategory(ownershipCategory)
                .urbanAddress(urbanAddress)
                .totalOwners(owners.size())
                .linkedOwnersCount(0)
                .eligibleForLinking(true)
                .owners(owners)
                .build();
    }
}
