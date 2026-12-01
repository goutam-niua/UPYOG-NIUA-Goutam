package org.upyog.family.web.contract.asset;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;
import org.egov.tracer.model.CustomException;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;

import java.util.UUID;

/**
 * Request payload envelope for standalone rural property CRUD operations (create, update, delete/deactivate).
 *
 * <p>Supports passing a declared {@link MemberProperty} with child {@link RuralPropertyDetail}.</p>
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Schema(description = "Request envelope for standalone rural property CRUD and lifecycle mutations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RuralPropertyRequest {

    /**
     * Standard UPYOG RequestInfo contract containing caller credentials and metadata.
     */
    @JsonProperty("RequestInfo")
    private RequestInfo requestInfo;

    /**
     * Complete family member property entity representing the declared rural property asset.
     */
    @Valid
    @JsonProperty("property")
    private MemberProperty property;

    /**
     * Target family business identifier (e.g. {@code FAM-2026-0001}).
     */
    @JsonProperty("familyId")
    private String familyId;

    /**
     * Target family member business identifier (e.g. {@code FAM-MBR-2026-000001}).
     */
    @JsonProperty("memberId")
    private String memberId;

    /**
     * Target property identifier for updates or deletions.
     */
    @JsonProperty("propertyId")
    private String propertyId;

    /**
     * Citizen {@code uuid} corresponding to the owner record in {@code egov-user}.
     */
    @JsonProperty("userUuid")
    private String userUuid;

    /**
     * Tenant identifier representing state or municipal authority.
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Locality type; defaults to {@code RURAL}.
     */
    @JsonProperty("localityType")
    private String localityType;

    /**
     * Ownership category: {@code INDIVIDUAL}, {@code JOINT}, or {@code ORGANISATION}.
     */
    @JsonProperty("ownershipType")
    private String ownershipType;

    /**
     * Flag indicating citizen confirmation of title declaration.
     */
    @JsonProperty("declarationConfirmed")
    private Boolean declarationConfirmed;

    /**
     * Detailed administrative and land revenue attributes for the rural property.
     */
    @Valid
    @JsonProperty("ruralPropertyDetail")
    private RuralPropertyDetail ruralPropertyDetail;

    /**
     * Resolves the citizen {@code userUuid} from this request wrapper or the enclosed property.
     *
     * @return resolved citizen user UUID string
     */
    public String resolveUserUuid() {
        if (StringUtils.isNotBlank(this.userUuid)) {
            return this.userUuid;
        }
        if (this.property != null && StringUtils.isNotBlank(this.property.getUserUuid())) {
            return this.property.getUserUuid();
        }
        if (this.requestInfo != null && this.requestInfo.getUserInfo() != null) {
            return this.requestInfo.getUserInfo().getUuid();
        }
        return null;
    }

    /**
     * Resolves the target {@link MemberProperty} composite, synthesizing one from flat fields if necessary.
     *
     * @return non-null resolved {@link MemberProperty} instance
     */
    public MemberProperty resolveProperty() {
        if (this.property != null) {
            if (StringUtils.isBlank(this.property.getId()) && StringUtils.isNotBlank(this.propertyId)) {
                this.property.setId(this.propertyId);
            }
            if (StringUtils.isBlank(this.property.getFamilyId()) && StringUtils.isNotBlank(this.familyId)) {
                this.property.setFamilyId(this.familyId);
            }
            if (StringUtils.isBlank(this.property.getMemberId()) && StringUtils.isNotBlank(this.memberId)) {
                this.property.setMemberId(this.memberId);
            }
            if (StringUtils.isBlank(this.property.getUserUuid()) && StringUtils.isNotBlank(this.userUuid)) {
                this.property.setUserUuid(this.userUuid);
            }
            if (StringUtils.isBlank(this.property.getTenantId()) && StringUtils.isNotBlank(this.tenantId)) {
                this.property.setTenantId(this.tenantId);
            }
            if (this.property.getRuralPropertyDetail() == null && this.ruralPropertyDetail != null) {
                this.property.setRuralPropertyDetail(this.ruralPropertyDetail);
            }
            return this.property;
        }

        if (StringUtils.isBlank(this.localityType)) {
            throw new CustomException(FamilyConstants.ERROR_LOCALITY_TYPE_MANDATORY, FamilyConstants.MSG_LOCALITY_TYPE_MANDATORY_DETAIL);
        }
        if (StringUtils.isBlank(this.ownershipType)) {
            throw new CustomException(FamilyConstants.ERROR_OWNERSHIP_TYPE_MANDATORY, FamilyConstants.MSG_OWNERSHIP_TYPE_MANDATORY_DETAIL);
        }
        MemberProperty synth = MemberProperty.builder()
                .id(StringUtils.isNotBlank(this.propertyId) ? this.propertyId : UUID.randomUUID().toString())
                .familyId(this.familyId)
                .memberId(this.memberId)
                .userUuid(resolveUserUuid())
                .tenantId(this.tenantId)
                .localityType(this.localityType)
                .ownershipType(this.ownershipType)
                .declarationConfirmed(this.declarationConfirmed)
                .ruralPropertyDetail(this.ruralPropertyDetail)
                .build();
        this.property = synth;
        return synth;
    }
}
