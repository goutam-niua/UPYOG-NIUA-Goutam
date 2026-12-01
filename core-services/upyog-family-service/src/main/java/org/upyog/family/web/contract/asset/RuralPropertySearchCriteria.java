package org.upyog.family.web.contract.asset;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.egov.common.contract.request.RequestInfo;

import java.util.List;

/**
 * Search criteria contract for querying citizen rural properties from {@code ug_family_member_property}
 * and {@code ug_family_member_rural_property}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
@Schema(description = "Search criteria envelope for querying citizen rural property assets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RuralPropertySearchCriteria {

    /**
     * Standard UPYOG RequestInfo contract.
     */
    @JsonProperty("RequestInfo")
    private RequestInfo requestInfo;

    /**
     * Nested criteria wrapper for clients wrapping filters inside {@code criteria}.
     */
    @JsonProperty("criteria")
    private RuralPropertySearchCriteria criteria;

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
     * Citizen {@code uuid} owning the property.
     */
    @JsonProperty("userUuid")
    private String userUuid;

    /**
     * List of citizen {@code uuid}s for batch querying.
     */
    @JsonProperty("userUuids")
    private List<String> userUuids;

    /**
     * Unique property record identifier (UUID primary key).
     */
    @JsonProperty("id")
    private String id;

    /**
     * List of unique property record IDs.
     */
    @JsonProperty("ids")
    private List<String> ids;

    /**
     * Target tenant identifier.
     */
    @JsonProperty("tenantId")
    private String tenantId;

    /**
     * Gram Panchayat governing authority.
     */
    @JsonProperty("gramPanchayat")
    private String gramPanchayat;

    /**
     * Revenue village name.
     */
    @JsonProperty("villageName")
    private String villageName;

    /**
     * Land revenue survey or Khasra plot identifier.
     */
    @JsonProperty("surveyNumber")
    private String surveyNumber;

    /**
     * Operational record status (e.g. {@code ACTIVE}, {@code INACTIVE}).
     */
    @JsonProperty("status")
    private String status;

    /**
     * Maximum number of records to return.
     */
    @JsonProperty("limit")
    @Builder.Default
    private Integer limit = 50;

    /**
     * Pagination offset.
     */
    @JsonProperty("offset")
    @Builder.Default
    private Integer offset = 0;

    /**
     * Resolves effective criteria unwrapping nested wrapper if present.
     *
     * @return resolved {@link RuralPropertySearchCriteria}
     */
    public RuralPropertySearchCriteria resolve() {
        return this.criteria != null ? this.criteria : this;
    }

    /**
     * Resolves effective citizen {@code userUuid}.
     *
     * @return resolved user UUID string
     */
    public String resolveUserUuid() {
        RuralPropertySearchCriteria effective = resolve();
        if (StringUtils.isNotBlank(effective.userUuid)) {
            return effective.userUuid;
        }
        if (effective.userUuids != null && !effective.userUuids.isEmpty()) {
            return effective.userUuids.get(0);
        }
        if (this.requestInfo != null && this.requestInfo.getUserInfo() != null) {
            return this.requestInfo.getUserInfo().getUuid();
        }
        return null;
    }

    /**
     * Determines whether this search criteria contains no query filter parameters.
     *
     * @return true if no filter fields are specified, false otherwise
     */
    public boolean isEmpty() {
        RuralPropertySearchCriteria eff = resolve();
        return StringUtils.isBlank(eff.familyId)
                && StringUtils.isBlank(eff.memberId)
                && StringUtils.isBlank(eff.userUuid)
                && (eff.userUuids == null || eff.userUuids.isEmpty())
                && StringUtils.isBlank(eff.id)
                && (eff.ids == null || eff.ids.isEmpty())
                && StringUtils.isBlank(eff.tenantId)
                && StringUtils.isBlank(eff.gramPanchayat)
                && StringUtils.isBlank(eff.villageName)
                && StringUtils.isBlank(eff.surveyNumber)
                && StringUtils.isBlank(eff.status);
    }
}
