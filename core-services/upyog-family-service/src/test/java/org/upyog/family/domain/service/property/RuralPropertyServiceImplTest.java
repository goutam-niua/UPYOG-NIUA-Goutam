package org.upyog.family.domain.service.property;

import org.egov.common.contract.request.RequestInfo;
import org.egov.common.contract.request.User;
import org.egov.tracer.model.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.upyog.family.config.FamilyConfiguration;
import org.upyog.family.persistence.repository.FamilyRepository;
import org.upyog.family.persistence.repository.MemberPropertyRepository;
import org.upyog.family.util.FamilyConstants;
import org.upyog.family.util.KafkaProducer;
import org.upyog.family.web.contract.AuditDetails;
import org.upyog.family.web.contract.Family;
import org.upyog.family.web.contract.FamilyMember;
import org.upyog.family.web.contract.FamilyRequest;
import org.upyog.family.web.contract.MemberProperty;
import org.upyog.family.web.contract.RuralPropertyDetail;
import org.upyog.family.web.contract.asset.RuralPropertyRequest;
import org.upyog.family.web.contract.asset.RuralPropertySearchCriteria;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests verifying business validations, security boundaries, and persister dispatching in {@link RuralPropertyServiceImpl}.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public class RuralPropertyServiceImplTest {

    /**
     * Mocked repository for member property database queries.
     */
    private MemberPropertyRepository propertyRepository;

    /**
     * Mocked repository for family aggregate lookups.
     */
    private FamilyRepository familyRepository;

    /**
     * Mocked Kafka producer for eGov persister dispatches.
     */
    private KafkaProducer kafkaProducer;

    /**
     * Mocked family configuration.
     */
    private FamilyConfiguration configuration;

    /**
     * Service under test.
     */
    private RuralPropertyServiceImpl service;

    /**
     * Sample test user UUID.
     */
    private static final String TEST_USER_UUID = "citizen-uuid-001";

    /**
     * Sample test member ID.
     */
    private static final String TEST_MEMBER_ID = "MEM-101";

    /**
     * Sample test family ID.
     */
    private static final String TEST_FAMILY_ID = "FAM-101";

    /**
     * Sample test property ID.
     */
    private static final String TEST_PROPERTY_ID = "prop-rural-001";

    /**
     * Sample test tenant ID.
     */
    private static final String TEST_TENANT_ID = "pb.amritsar";

    /**
     * Kafka update topic name.
     */
    private static final String UPDATE_TOPIC = "update-ug-family";

    /**
     * Sets up mock collaborators and initializes service under test before each test case.
     */
    @BeforeEach
    public void setUp() {
        propertyRepository = mock(MemberPropertyRepository.class);
        familyRepository = mock(FamilyRepository.class);
        kafkaProducer = mock(KafkaProducer.class);
        configuration = mock(FamilyConfiguration.class);

        when(configuration.getUpdateFamilyTopic()).thenReturn(UPDATE_TOPIC);

        service = new RuralPropertyServiceImpl(
                propertyRepository,
                familyRepository,
                kafkaProducer,
                configuration
        );
    }

    /**
     * Helper creating sample Family aggregate with an active member.
     *
     * @return test Family aggregate
     */
    private Family createTestFamily() {
        FamilyMember member = FamilyMember.builder()
                .memberId(TEST_MEMBER_ID)
                .userUuid(TEST_USER_UUID)
                .active(true)
                .properties(new ArrayList<>())
                .build();

        return Family.builder()
                .familyId(TEST_FAMILY_ID)
                .tenantId(TEST_TENANT_ID)
                .members(new ArrayList<>(Collections.singletonList(member)))
                .auditDetails(AuditDetails.builder().createdBy("system").createdTime(System.currentTimeMillis()).build())
                .build();
    }

    /**
     * Helper creating sample RequestInfo.
     *
     * @return test RequestInfo envelope
     */
    private RequestInfo createTestRequestInfo() {
        User userInfo = User.builder()
                .uuid(TEST_USER_UUID)
                .build();
        return RequestInfo.builder()
                .userInfo(userInfo)
                .build();
    }

    /**
     * Verifies that creating rural property successfully attaches to family member and pushes to Kafka persister topic.
     */
    @Test
    @DisplayName("Should successfully create rural property and push family update to Kafka")
    public void testCreateRuralProperty_Success() {
        Family family = createTestFamily();
        when(familyRepository.findByFamilyIdAndTenantId(eq(TEST_FAMILY_ID), eq(TEST_TENANT_ID)))
                .thenReturn(Optional.of(family));

        RuralPropertyDetail ruralDetail = RuralPropertyDetail.builder()
                .gramPanchayat("Rampur")
                .villageName("Fatehpur")
                .surveyNumber("SUR-555")
                .build();

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .familyId(TEST_FAMILY_ID)
                .tenantId(TEST_TENANT_ID)
                .userUuid(TEST_USER_UUID)
                .memberId(TEST_MEMBER_ID)
                .localityType("RURAL")
                .ownershipType("INDIVIDUAL")
                .ruralPropertyDetail(ruralDetail)
                .build();

        MemberProperty result = service.createRuralProperty(request);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(FamilyConstants.LOCALITY_TYPE_RURAL, result.getLocalityType());
        assertEquals(FamilyConstants.STATUS_ACTIVE, result.getStatus());
        assertEquals(TEST_FAMILY_ID, result.getFamilyId());
        assertEquals(TEST_MEMBER_ID, result.getMemberId());

        ArgumentCaptor<FamilyRequest> captor = ArgumentCaptor.forClass(FamilyRequest.class);
        verify(kafkaProducer, times(1)).push(eq(UPDATE_TOPIC), captor.capture());
        FamilyRequest sentRequest = captor.getValue();
        assertNotNull(sentRequest);
        assertEquals(TEST_FAMILY_ID, sentRequest.getFamily().getFamilyId());
    }

    /**
     * Verifies that creating rural property without mandatory Gram Panchayat throws RURAL_PROPERTY_MANDATORY_FIELDS exception.
     */
    @Test
    @DisplayName("Should throw RURAL_PROPERTY_MANDATORY_FIELDS when gram panchayat or village is missing")
    public void testCreateRuralProperty_MissingFields_ThrowsException() {
        RuralPropertyDetail ruralDetail = RuralPropertyDetail.builder()
                .villageName("Fatehpur")
                .build();

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .familyId(TEST_FAMILY_ID)
                .tenantId(TEST_TENANT_ID)
                .localityType("RURAL")
                .ownershipType("INDIVIDUAL")
                .ruralPropertyDetail(ruralDetail)
                .build();

        CustomException ex = assertThrows(CustomException.class, () -> service.createRuralProperty(request));
        assertEquals(FamilyConstants.ERROR_RURAL_PROPERTY_MANDATORY_FIELDS, ex.getCode());
    }

    /**
     * Verifies updating rural property details and dispatching update event to Kafka.
     */
    @Test
    @DisplayName("Should successfully update rural property and push to Kafka")
    public void testUpdateRuralProperty_Success() {
        Family family = createTestFamily();
        MemberProperty existingProp = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .localityType("RURAL")
                .status("ACTIVE")
                .ruralPropertyDetail(RuralPropertyDetail.builder().gramPanchayat("OldGP").villageName("OldVillage").build())
                .build();
        family.getMembers().get(0).getProperties().add(existingProp);

        when(familyRepository.findByFamilyIdAndTenantId(eq(TEST_FAMILY_ID), eq(TEST_TENANT_ID)))
                .thenReturn(Optional.of(family));

        RuralPropertyDetail updatedDetail = RuralPropertyDetail.builder()
                .gramPanchayat("NewGP")
                .villageName("NewVillage")
                .build();

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .familyId(TEST_FAMILY_ID)
                .tenantId(TEST_TENANT_ID)
                .propertyId(TEST_PROPERTY_ID)
                .localityType("RURAL")
                .ownershipType("INDIVIDUAL")
                .ruralPropertyDetail(updatedDetail)
                .build();

        MemberProperty result = service.updateRuralProperty(request);

        assertNotNull(result);
        assertEquals(TEST_PROPERTY_ID, result.getId());
        assertEquals("NewGP", result.getRuralPropertyDetail().getGramPanchayat());
        verify(kafkaProducer, times(1)).push(eq(UPDATE_TOPIC), any(FamilyRequest.class));
    }

    /**
     * Verifies rural property search calls repository search method.
     */
    @Test
    @DisplayName("Should search rural properties matching criteria")
    public void testSearchRuralProperties() {
        MemberProperty prop = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .localityType("RURAL")
                .status("ACTIVE")
                .build();
        when(propertyRepository.searchRuralProperties(any(RuralPropertySearchCriteria.class)))
                .thenReturn(Collections.singletonList(prop));

        RuralPropertySearchCriteria criteria = RuralPropertySearchCriteria.builder()
                .userUuid(TEST_USER_UUID)
                .tenantId(TEST_TENANT_ID)
                .build();

        List<MemberProperty> results = service.searchRuralProperties(criteria, null);
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(TEST_PROPERTY_ID, results.get(0).getId());
    }

    /**
     * Verifies deleting rural property deactivates it and pushes update event to Kafka.
     */
    @Test
    @DisplayName("Should deactivate rural property and push to Kafka")
    public void testDeleteRuralProperty_Success() {
        Family family = createTestFamily();
        MemberProperty existingProp = MemberProperty.builder()
                .id(TEST_PROPERTY_ID)
                .familyId(TEST_FAMILY_ID)
                .localityType("RURAL")
                .status("ACTIVE")
                .build();
        family.getMembers().get(0).getProperties().add(existingProp);

        when(propertyRepository.findPropertyById(eq(TEST_PROPERTY_ID), eq(TEST_TENANT_ID)))
                .thenReturn(Optional.of(existingProp));
        when(familyRepository.findByFamilyIdAndTenantId(eq(TEST_FAMILY_ID), eq(TEST_TENANT_ID)))
                .thenReturn(Optional.of(family));

        RuralPropertyRequest request = RuralPropertyRequest.builder()
                .requestInfo(createTestRequestInfo())
                .familyId(TEST_FAMILY_ID)
                .tenantId(TEST_TENANT_ID)
                .propertyId(TEST_PROPERTY_ID)
                .localityType("RURAL")
                .ownershipType("INDIVIDUAL")
                .build();

        MemberProperty result = service.deleteRuralProperty(request);
        assertNotNull(result);
        assertEquals(FamilyConstants.STATUS_INACTIVE, result.getStatus());
        verify(kafkaProducer, times(1)).push(eq(UPDATE_TOPIC), any(FamilyRequest.class));
    }
}
