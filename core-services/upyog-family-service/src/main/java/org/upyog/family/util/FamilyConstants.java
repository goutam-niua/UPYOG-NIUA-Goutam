package org.upyog.family.util;

/**
 * Common constants, domain values, error codes, and validation messages for UPYOG Family Service.
 * Centralized constant class serving as the single source of truth across all modules.
 *
 * @author UPYOG Team
 * @since 1.0.0
 */
public final class FamilyConstants {

    /**
     * Private constructor to prevent instantiation of utility constants class.
     */
    private FamilyConstants() {
        // Prevent instantiation
    }

    // ==========================================
    // System & Audit
    // ==========================================
    public static final String SYSTEM_USER = "SYSTEM";

    // ==========================================
    // Family & Member Statuses
    // ==========================================
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_EXITED = "EXITED";
    public static final String STATUS_SPLIT = "SPLIT";
    public static final String STATUS_MERGED = "MERGED";
    public static final String STATUS_STAGED = "STAGED";
    public static final String STATUS_FOUND = "FOUND";
    public static final String STATUS_JOINED = "JOINED";
    public static final String STATUS_READY_FOR_JIT = "READY_FOR_JIT_PROVISION";

    // ==========================================
    // Workflow Actions
    // ==========================================
    public static final String ACTION_APPLY = "APPLY";
    public static final String ACTION_APPROVE = "APPROVE";
    public static final String ACTION_REJECT = "REJECT";

    // ==========================================
    // Family Types
    // ==========================================
    public static final String TYPE_UPYOG_INTERNAL = "UPYOG_INTERNAL";
    public static final String TYPE_STATE_REGISTRY = "STATE_REGISTRY";

    // ==========================================
    // Member Relationships with HoF
    // ==========================================
    public static final String RELATIONSHIP_SELF = "SELF";
    /**
     * @deprecated In accordance with MDMS taxonomy (#356), {@code HEAD} relationship is deactivated
     *             and {@code SELF} is used for Head of Family. Retained for backwards compatibility.
     */
    @Deprecated
    public static final String RELATIONSHIP_HEAD = "HEAD";
    public static final String RELATIONSHIP_SPOUSE = "SPOUSE";
    public static final String RELATIONSHIP_SON = "SON";
    public static final String RELATIONSHIP_DAUGHTER = "DAUGHTER";
    public static final String RELATIONSHIP_CHILD = "CHILD";
    public static final String RELATIONSHIP_FATHER = "FATHER";
    public static final String RELATIONSHIP_MOTHER = "MOTHER";
    public static final String RELATIONSHIP_BROTHER = "BROTHER";
    public static final String RELATIONSHIP_SISTER = "SISTER";
    public static final String RELATIONSHIP_GRANDFATHER = "GRANDFATHER";
    public static final String RELATIONSHIP_GRANDMOTHER = "GRANDMOTHER";
    public static final String RELATIONSHIP_GRANDSON = "GRANDSON";
    public static final String RELATIONSHIP_GRANDDAUGHTER = "GRANDDAUGHTER";
    public static final String RELATIONSHIP_DAUGHTER_IN_LAW = "DAUGHTER_IN_LAW";
    public static final String RELATIONSHIP_SON_IN_LAW = "SON_IN_LAW";
    public static final String RELATIONSHIP_DEPENDENT = "DEPENDENT";
    public static final String RELATIONSHIP_GUARDIAN = "GUARDIAN";
    public static final String RELATIONSHIP_OTHER = "OTHER";

    // ==========================================
    // Family Categories
    // ==========================================
    public static final String CATEGORY_GENERAL = "GENERAL";
    public static final String CATEGORY_OBC = "OBC";
    public static final String CATEGORY_SC = "SC";
    public static final String CATEGORY_ST = "ST";
    public static final String CATEGORY_EWS = "EWS";

    // ==========================================
    // Member Exit Reasons
    // ==========================================
    public static final String EXIT_REASON_MARRIAGE = "MARRIAGE";
    public static final String EXIT_REASON_RELOCATION = "RELOCATION";
    public static final String EXIT_REASON_DEMISE = "DEMISE";
    public static final String EXIT_REASON_OTHER = "OTHER";

    // ==========================================
    // MDMS Modules & Masters
    // ==========================================
    public static final String MDMS_MODULE_COMMON_MASTERS = "common-masters";
    public static final String MDMS_MASTER_FAMILY_RELATIONSHIP = "FamilyRelationship";
    public static final String MDMS_MASTER_FAMILY_CATEGORY = "FamilyCategory";
    public static final String MDMS_MASTER_FAMILY_CONFIGURATION = "FamilyConfiguration";
    public static final String MDMS_MASTER_OCCUPATION = "Occupation";
    public static final String MDMS_MODULE_PROPERTY_TAX = "PropertyTax";
    public static final String MDMS_MASTER_PROPERTY_TYPE = "PropertyType";
    public static final String MDMS_MASTER_USAGE_CATEGORY = "UsageCategory";
    public static final String MDMS_MASTER_PROPERTY_OWNERSHIP_TYPE = "PropertyOwnershipType";
    public static final String MDMS_MASTER_OWNERSHIP_CATEGORY = "OwnerShipCategory";

    // ==========================================
    // Prefixes & Sources
    // ==========================================
    public static final String PREFIX_FAM = "FAM-";
    public static final String PREFIX_MEM = "MEM-";
    public static final String PREFIX_REF = "REF-";
    public static final String PREFIX_EXT = "EXT_";
    public static final String SOURCE_CITIZEN_PORTAL = "CITIZEN_PORTAL";
    public static final String SOURCE_CSC = "CSC";
    public static final String SOURCE_STATE_REGISTRY_WRAPPER = "STATE_REGISTRY_WRAPPER";

    // ==========================================
    // Error Codes
    // ==========================================
    public static final String ERROR_INVALID_REQUEST = "INVALID_REQUEST";
    public static final String ERROR_FAMILY_NOT_SUPPORTED = "FAMILY_NOT_SUPPORTED";
    public static final String ERROR_OPERATION_NOT_ALLOWED = "OPERATION_NOT_ALLOWED";
    public static final String ERROR_FAMILY_NOT_FOUND = "FAMILY_NOT_FOUND";
    public static final String ERROR_HEAD_OF_FAMILY_REQUIRED = "HEAD_OF_FAMILY_REQUIRED";
    public static final String ERROR_DUPLICATE_HEAD = "DUPLICATE_HEAD_OF_FAMILY";
    public static final String ERROR_HEAD_UUID_MISMATCH = "HEAD_UUID_MISMATCH";
    public static final String ERROR_MEMBER_ALREADY_EXISTS = "MEMBER_ALREADY_EXISTS_IN_ACTIVE_FAMILY";
    public static final String ERROR_USER_NOT_FOUND = "CITIZEN_NOT_FOUND";
    public static final String ERROR_FILESTORE_NOT_FOUND = "FILESTORE_NOT_FOUND";
    public static final String ERROR_INVALID_CATEGORY = "INVALID_FAMILY_CATEGORY";
    public static final String ERROR_INVALID_RELATIONSHIP = "INVALID_RELATIONSHIP";
    public static final String ERROR_INVALID_SPLIT = "INVALID_FAMILY_SPLIT";
    public static final String ERROR_INVALID_MERGE = "INVALID_FAMILY_MERGE";

    // Specialized Member & HoF Action Error Codes
    public static final String ERROR_CONSENT_INVALID = "INVALID_AADHAAR_CONSENT";
    public static final String ERROR_MEMBER_NOT_FOUND = "FAMILY_MEMBER_NOT_FOUND";
    public static final String ERROR_HEAD_CANNOT_LEAVE = "HEAD_CANNOT_LEAVE_WITHOUT_TRANSFER";
    public static final String ERROR_INVALID_HOF_ASSIGNMENT = "INVALID_HOF_ASSIGNMENT";
    public static final String ERROR_ALREADY_HEAD = "MEMBER_ALREADY_HEAD_OF_FAMILY";
    public static final String ERROR_MEMBER_INACTIVE = "FAMILY_MEMBER_ALREADY_INACTIVE";
    public static final String ERROR_UNAUTHORIZED_ACCESS = "UNAUTHORIZED_ACCESS";
    public static final String ERROR_USER_NOT_VERIFIED = "USER_NOT_VERIFIED";
    public static final String ERROR_MEMBER_ASSET_SYNC_FAILED = "MEMBER_ASSET_SYNC_FAILED";
    public static final String ERROR_WORKFLOW = "WORKFLOW_ERROR";

    // State Registry Integration Error Codes
    public static final String ERROR_INVALID_STATE_FAMILY_REQUEST = "INVALID_STATE_FAMILY_REQUEST";
    public static final String ERROR_INVALID_STATE_FAMILY_ID = "INVALID_STATE_FAMILY_ID";
    public static final String ERROR_INVALID_TENANT_ID = "INVALID_TENANT_ID";
    public static final String ERROR_INVALID_MEMBERS_LIST = "INVALID_MEMBERS_LIST";
    public static final String ERROR_STATE_FAMILY_NOT_FOUND = "STATE_FAMILY_NOT_FOUND";

    // ==========================================
    // Locality Types & Default Values
    // ==========================================
    public static final String LOCALITY_TYPE_URBAN = "URBAN";
    public static final String LOCALITY_TYPE_RURAL = "RURAL";
    public static final String CONSENT_TOKEN_PREFIX = "CONSENT-VERIFIED-";
    public static final String DEFAULT_CITIZEN_NAME = "Citizen";

    // ==========================================
    // JSON Keys & Query Parameters
    // ==========================================
    public static final String JSON_KEY_USER = "user";
    public static final String JSON_KEY_REQUEST_INFO = "RequestInfo";
    public static final String JSON_KEY_MOBILE_NUMBER = "mobileNumber";
    public static final String JSON_KEY_UUID = "uuid";
    public static final String JSON_KEY_NAME = "name";
    public static final String JSON_KEY_USER_NAME = "userName";
    public static final String JSON_KEY_GENDER = "gender";
    public static final String PARAM_TENANT_ID = "tenantId";
    public static final String JSON_KEY_REFERENCE_ID = "referenceId";
    public static final String JSON_KEY_OTP = "otp";
    public static final String JSON_KEY_TXN_ID = "txnId";
    public static final String JSON_KEY_IS_VERIFIED = "isVerified";
    public static final String JSON_KEY_AADHAAR_NUMBER = "aadhaarNumber";
    public static final String JSON_KEY_MASKED_AADHAAR = "maskedAadhaar";
    public static final String JSON_KEY_TYPE = "type";
    public static final String JSON_KEY_ACTIVE = "active";
    public static final String JSON_KEY_USER_UUID = "userUuid";
    public static final String JSON_KEY_FAMILY_ID = "familyId";
    public static final String JSON_KEY_CASTE = "caste";
    public static final String JSON_KEY_IS_SPECIALLY_ABLED = "isSpeciallyAbled";
    public static final String JSON_KEY_DOCUMENTS = "documents";
    public static final String JSON_KEY_PROPERTIES = "properties";
    public static final String JSON_KEY_INCOME = "income";
    public static final String JSON_KEY_VEHICLES = "vehicles";
    public static final String JSON_KEY_MEMBERS = "members";
    public static final String JSON_KEY_DOB = "dob";
    public static final String JSON_KEY_IS_IDENTITY_VERIFIED = "isIdentityVerified";
    public static final String JSON_KEY_PHOTO = "photo";
    public static final String JSON_KEY_EMAIL_ID = "emailId";
    public static final String JSON_KEY_STATUS = "status";
    public static final String JSON_KEY_FATHER_NAME = "fatherName";
    public static final String JSON_KEY_MOTHER_NAME = "motherName";
    public static final String JSON_KEY_SPOUSE_NAME = "spouseName";
    public static final String JSON_KEY_GUARDIAN = "guardian";
    public static final String JSON_KEY_GUARDIAN_RELATION = "guardianRelation";
    public static final String JSON_KEY_ALTERNATE_MOBILE_NUMBER = "alternateMobileNumber";

    public static final String USER_TYPE_CITIZEN = "CITIZEN";
    public static final String USER_TYPE_EMPLOYEE = "EMPLOYEE";
    public static final String GENDER_OTHERS = "OTHERS";
    public static final String STATUS_OK = "OK";
    public static final String KEY_MEMBER_ASSET_SYNC_STATUS = "memberAssetSyncStatus";
    public static final String KEY_MEMBER_ASSET_SYNC_TIMESTAMP = "memberAssetSyncTimestamp";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_PARTIAL_SUCCESS = "PARTIAL_SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    public static final String ASSET_SYNC_STATUS_NOT_APPLICABLE = "NOT_APPLICABLE";

    public static final String MSG_PROPERTY_OWNERSHIP_TYPE_MANDATORY = "Property ownershipType is mandatory.";
    public static final String MSG_INVALID_OWNERSHIP_TYPE_PREFIX = "Invalid property ownershipType: ";
    public static final String MSG_PROPERTY_OWNERSHIP_TYPE_NOT_CONFIGURED = "Property ownership types master is not configured or unavailable in MDMS for tenant: ";

    // ==========================================
    // Validation & Error Messages
    // ==========================================
    public static final String MSG_MEMBER_ASSET_SYNC_FAILED = "Failed to synchronize declared member assets to core user registry. Please retry or contact system administrator.";
    public static final String MSG_HEAD_OF_FAMILY_MANDATORY = "A family unit must have exactly one Head of Family (HoF) with is_head=true";
    public static final String MSG_FAMILY_TENANT_REQUIRED = "Tenant ID is mandatory for family operations";
    public static final String MSG_FAMILY_ID_REQUIRED = "Family ID is mandatory";
    public static final String MSG_USER_NOT_VERIFIED = "User identity is not verified in database. Citizen must verify their profile (via Aadhaar/e-KYC) before performing family operations.";
    public static final String MSG_FAMILY_BODY_NULL = "Family request body cannot be null";
    public static final String MSG_HEAD_UUID_MISMATCH = "family.headUserUuid must match the userUuid of the member where isHead is true";
    public static final String MSG_MEMBER_USER_UUID_REQUIRED = "Every family member must have a valid userUuid";
    public static final String MSG_DOCUMENT_FILESTORE_ID_MANDATORY = "Document filestoreId is mandatory";
    public static final String MSG_LOCALITY_TYPE_MANDATORY = "Property localityType is mandatory (URBAN or RURAL)";
    public static final String MSG_RURAL_PROPERTY_DETAIL_REQUIRED = "ruralPropertyDetail is required for RURAL property";
    public static final String MSG_RURAL_GRAM_PANCHAYAT_VILLAGE_MANDATORY = "gramPanchayat and villageName are mandatory for rural property";
    public static final String MSG_URBAN_PROPERTY_DETAIL_REQUIRED = "urbanPropertyDetail is required for URBAN property";
    public static final String MSG_UPYOG_PROPERTY_ID_MANDATORY = "upyogPropertyId is mandatory for urban property";
    public static final String MSG_INVALID_LOCALITY_TYPE_PREFIX = "Invalid localityType: ";
    public static final String MSG_INVALID_LOCALITY_TYPE_SUFFIX = ". Must be URBAN or RURAL";
    public static final String MSG_VEHICLE_NUMBER_MANDATORY = "vehicleNumber is mandatory for declared vehicle";
    public static final String MSG_TARGET_FAMILY_NOT_EXISTS = "Target family does not exist";
    public static final String MSG_PARENT_FAMILY_NOT_ACTIVE = "Parent family is not in ACTIVE state";
    public static final String MSG_MERGE_FAMILY_INTO_ITSELF = "Cannot merge a family unit into itself";
    public static final String MSG_SURVIVING_FAMILY_NOT_ACTIVE = "Surviving family is not ACTIVE";
    public static final String MSG_MERGING_FAMILY_NOT_ACTIVE = "Merging family is not ACTIVE";
    public static final String MSG_FAMILY_NOT_FOUND_PREFIX = "Family not found: ";
    public static final String MSG_PARENT_FAMILY_NOT_FOUND_PREFIX = "Parent family not found: ";
    public static final String MSG_USER_HOST_NOT_CONFIGURED = "egov.user.host is not configured";
    public static final String MSG_USER_SEARCH_PATH_NOT_CONFIGURED = "egov.user.search.path is not configured";
    public static final String MSG_USER_CREATE_PATH_NOT_CONFIGURED = "egov.user.create.path is not configured";
    public static final String MSG_FAMILY_CONFIGURATION_REQUIRED = "FamilyConfiguration is required";
    public static final String MSG_REQUESTER_DX_HOST_NOT_CONFIGURED = "requester.services.dx.host is not configured";
    public static final String MSG_REQUESTER_DX_VERIFY_PATH_NOT_CONFIGURED = "requester.services.dx.verify.otp.path is not configured";
    public static final String MSG_CALLER_INFO_REQUIRED_SEND_OTP = "Authenticated caller information is required to send family OTP.";
    public static final String MSG_CALLER_INFO_REQUIRED_VERIFY_OTP = "Authenticated caller information is required to verify family OTP.";
    public static final String MSG_OTP_REFERENCE_ID_MANDATORY = "referenceId is mandatory for OTP verification.";
    public static final String MSG_INVALID_EXPIRED_OTP = "Invalid or expired OTP entered.";
    public static final String MSG_HOF_RECORD_NOT_ASSOCIATED_PREFIX = "Head of family record not associated with family: ";
    public static final String MSG_HOF_MOBILE_NOT_FOUND = "Mobile number for Head of Family not found.";
    public static final String MSG_FAMILY_ID_PREFIX = "Family with ID ";
    public static final String MSG_NOT_FOUND_SUFFIX = " not found.";
    public static final String MSG_CANNOT_SEND_OTP_INACTIVE_FAMILY_PREFIX = "Cannot send OTP for inactive or closed family: ";
    public static final String MSG_CANNOT_VERIFY_OTP_INACTIVE_FAMILY_PREFIX = "Cannot verify OTP for inactive family: ";
    public static final String MSG_DUPLICATE_MEMBER_UUID_PREFIX = "Duplicate member userUuid found in request: ";
    public static final String MSG_CITIZEN_ALREADY_ACTIVE_PREFIX = "Citizen profile ";
    public static final String MSG_CITIZEN_ALREADY_ACTIVE_SUFFIX = " is already an active member of family: ";
    public static final String MSG_FILESTORE_NOT_FOUND_PREFIX = "FileStore ID does not exist or is inaccessible: ";
    public static final String MSG_CANNOT_UPDATE_FAMILY_STATUS_PREFIX = "Cannot update family with status: ";
    public static final String MSG_ONLY_HOF_AUTHORIZED_UPDATE = "Only the Head of Family is authorized to update family metadata.";
    public static final String MSG_ONLY_PARENT_HOF_AUTHORIZED_SPLIT = "Only the parent family Head of Family is authorized to initiate a family split.";
    public static final String MSG_SPLITTING_MEMBER_NOT_ACTIVE_PREFIX = "Member UUID ";
    public static final String MSG_SPLITTING_MEMBER_NOT_ACTIVE_SUFFIX = " is not an active member of parent family";
    public static final String MSG_NEW_HOF_MUST_BE_SPLITTING_PREFIX = "New family Head of Family (";
    public static final String MSG_NEW_HOF_MUST_BE_SPLITTING_SUFFIX = ") must be among the splitting members";
    public static final String MSG_CANNOT_SPLIT_ALL_MEMBERS = "Cannot split all members from parent family. At least one member must remain in the parent unit.";
    public static final String MSG_SURVIVING_FAMILY_NOT_FOUND_PREFIX = "Surviving family not found: ";
    public static final String MSG_MERGING_FAMILY_NOT_FOUND_PREFIX = "Merging family not found: ";
    public static final String MSG_ONLY_HOF_AUTHORIZED_MERGE = "Only the Head of Family of one of the merging family units is authorized to merge families.";
    public static final String MSG_COMMON_HOF_MUST_BELONG_PREFIX = "Nominated common Head of Family (";
    public static final String MSG_COMMON_HOF_MUST_BELONG_SUFFIX = ") must belong to one of the merging families";
    public static final String MSG_CALLER_ALREADY_MEMBER_PREFIX = "Caller ";
    public static final String MSG_CALLER_ALREADY_MEMBER_SUFFIX = " is already an active member of family ";
    public static final String MSG_CALLER_INFO_REQUIRED_VERIFY = "Authenticated caller information (RequestInfo.userInfo.uuid) is required.";
    public static final String MSG_USER_UUID_REQUIRED_VERIFY = "User UUID is required for identity verification check.";
    public static final String MSG_CITIZEN_NOT_FOUND_REGISTRY_PREFIX = "Citizen profile not found in user registry for UUID: ";
    public static final String MSG_RELATIONSHIP_CACHE_TTL_NOT_CONFIGURED = "family.relationship.cache.ttl is not configured";
    public static final String MSG_RELATIONSHIP_CANNOT_BE_BLANK = "Relationship with Head of Family cannot be blank";
    public static final String MSG_INVALID_RELATIONSHIP_PREFIX = "Invalid relationship: '";
    public static final String MSG_MUST_BE_ONE_OF_SUFFIX = "'. Must be one of: ";
    public static final String MSG_INVALID_CATEGORY_PREFIX = "Invalid socio-economic category: '";
    public static final String MSG_ALLOWED_SUFFIX = "'. Allowed: ";
    public static final String MSG_INVALID_OCCUPATION_PREFIX = "Invalid occupation: '";
    public static final String MSG_INVALID_PROPERTY_TYPE_PREFIX = "Invalid propertyType: '";
    public static final String MSG_INVALID_PROPERTY_USAGE_PREFIX = "Invalid propertyUsage: '";
    public static final String MSG_MDMS_HOST_NOT_CONFIGURED = "egov.mdms.host is not configured";
    public static final String MSG_MDMS_SEARCH_PATH_NOT_CONFIGURED = "egov.mdms.search.path is not configured";
    public static final String MSG_FAMILY_MDMS_MODULE_NOT_CONFIGURED = "family.mdms.module is not configured";
    public static final String MSG_FAMILY_MDMS_RELATIONSHIP_MASTER_NOT_CONFIGURED = "family.mdms.relationship.master is not configured";
    public static final String MSG_TENANT_ID_MANDATORY = "tenantId is mandatory";
    public static final String MSG_INVALID_RESIDENCE_PROPERTY_PREFIX = "Family residence property ID '";
    public static final String MSG_INVALID_RESIDENCE_PROPERTY_SUFFIX = "' does not match any declared property or survey number of family members";
    public static final String MSG_FAMILY_WORKFLOW_REQ_NULL = "FamilyRequest or Family object cannot be null for workflow transition";
    public static final String MSG_WORKFLOW_DATA_EMPTY = "Workflow data cannot be empty in payload";
    public static final String MSG_WORKFLOW_EMPTY_PROCESS_INSTANCES = "Workflow response contains no process instances";

    // ==========================================
    // IdGen Configuration & Execution Messages
    // ==========================================
    public static final String MSG_IDGEN_HOST_NOT_CONFIGURED = "egov.idgen.host is not configured";
    public static final String MSG_IDGEN_FAMILY_ID_NOT_CONFIGURED = "egov.idgen.family.id.name is not configured";
    public static final String MSG_IDGEN_FAMILY_ID_FAILED = "Failed to generate family ID from idgen";
    public static final String MSG_IDGEN_MEMBER_ID_NOT_CONFIGURED = "egov.idgen.member.id.name is not configured";
    public static final String MSG_IDGEN_MEMBER_ID_FAILED = "Failed to generate member ID from idgen";
    public static final String MSG_IDGEN_APPLICATION_NUM_NOT_CONFIGURED = "egov.idgen.family.application.num is not configured";
    public static final String MSG_IDGEN_APPLICATION_NUM_FAILED = "Failed to generate application number from idgen";

    // ==========================================
    // Urban Property Verification Constants
    // ==========================================
    public static final String ERROR_PROPERTY_CONSENT_TOKEN_REQUIRED = "PROPERTY_CONSENT_TOKEN_REQUIRED";
    public static final String MSG_PROPERTY_CONSENT_TOKEN_REQUIRED = "Consent token is mandatory for urban property declaration: ";
    public static final String ERROR_INVALID_PROPERTY_CONSENT_TOKEN = "INVALID_PROPERTY_CONSENT_TOKEN";
    public static final String MSG_INVALID_PROPERTY_CONSENT_TOKEN_PREFIX = "Invalid or expired OTP consent token for urban property: ";
    public static final String PROP_JSON_REQUEST_INFO = "RequestInfo";
    public static final String PROP_JSON_PROPERTY_ID = "propertyId";
    public static final String PROP_JSON_CONSENT_TOKEN = "consentToken";
    public static final String PROP_JSON_VALID = "valid";
    public static final String MSG_USER_CLIENT_UNAVAILABLE = "User verification client is unavailable";
    public static final String MSG_USER_CLIENT_UNAVAILABLE_FOR_CONSENT = "User verification client is unavailable for validating property consent";

    // ==========================================
    // Property Linking, OTP & Consent Constants
    // ==========================================
    /** Constant for property document reference type. */
    public static final String REFERENCE_TYPE_PROPERTY = "PROPERTY";

    /** Tracking reference ID prefix for property OTP challenges. */
    public static final String PREFIX_PROP_REF = "PROP-REF-";

    /** Property authorization consent token prefix. */
    public static final String PREFIX_PROP_CONSENT = "PROP-CONSENT-";

    /** Default pagination search limit for property queries. */
    public static final int DEFAULT_PROPERTY_SEARCH_LIMIT = 50;

    /** Property ownership category constant for individual single owner. */
    public static final String OWNERSHIP_CATEGORY_INDIVIDUAL_SINGLEOWNER = "INDIVIDUAL.SINGLEOWNER";

    /** Keyword identifying multiple ownership in category string. */
    public static final String OWNERSHIP_KEYWORD_MULTIPLE = "MULTIPLE";

    /** Keyword identifying joint ownership in category string. */
    public static final String OWNERSHIP_KEYWORD_JOINT = "JOINT";

    /** Property ownership type constant for individual ownership. */
    public static final String OWNERSHIP_TYPE_INDIVIDUAL = "INDIVIDUAL";

    /** Query parameter name for property assessment IDs. */
    public static final String PARAM_PROPERTY_IDS = "propertyIds";

    /** JSON key for Properties array in remote property-services responses. */
    public static final String JSON_KEY_PROPERTIES_PASCAL = "Properties";

    /** JSON key for door number in address. */
    public static final String JSON_KEY_DOOR_NO = "doorNo";

    /** JSON key for building name in address. */
    public static final String JSON_KEY_BUILDING_NAME = "buildingName";

    /** JSON key for street name in address. */
    public static final String JSON_KEY_STREET = "street";

    /** JSON key for locality object in address. */
    public static final String JSON_KEY_LOCALITY = "locality";

    /** JSON key for city in address. */
    public static final String JSON_KEY_CITY = "city";

    /** JSON key for owners array. */
    public static final String JSON_KEY_OWNERS = "owners";

    /** JSON key for isPrimaryOwner flag. */
    public static final String JSON_KEY_IS_PRIMARY_OWNER = "isPrimaryOwner";

    /** JSON key for ownership percentage. */
    public static final String JSON_KEY_OWNERSHIP_PERCENTAGE = "ownershipPercentage";

    /** JSON key for ownership category. */
    public static final String JSON_KEY_OWNERSHIP_CATEGORY = "ownershipCategory";

    /** JSON key for property type. */
    public static final String JSON_KEY_PROPERTY_TYPE = "propertyType";

    /** JSON key for address composite. */
    public static final String JSON_KEY_ADDRESS = "address";

    // Property Error Codes
    /** Error code when property OTP request payload is invalid. */
    public static final String ERROR_INVALID_PROPERTY_OTP_REQUEST = "INVALID_PROPERTY_OTP_REQUEST";

    /** Error code when rate limit for OTP generation is exceeded. */
    public static final String ERROR_OTP_RATE_LIMIT_EXCEEDED = "OTP_RATE_LIMIT_EXCEEDED";

    /** Error code when target property is not found in property-services. */
    public static final String ERROR_PROPERTY_NOT_FOUND = "PROPERTY_NOT_FOUND";

    /** Error code when remote OTP client fails to send SMS. */
    public static final String ERROR_OTP_DISPATCH_FAILED = "OTP_DISPATCH_FAILED";

    /** Error code when mandatory environment configuration is missing. */
    public static final String ERROR_CONFIGURATION_ERROR = "CONFIGURATION_ERROR";

    /** Error code when OTP verify request parameters are missing. */
    public static final String ERROR_INVALID_OTP_VERIFY_REQUEST = "INVALID_OTP_VERIFY_REQUEST";

    /** Error code when OTP verification challenge session is missing or expired. */
    public static final String ERROR_INVALID_OTP_SESSION = "INVALID_OTP_SESSION";

    /** Error code when maximum failed verification attempts are exhausted. */
    public static final String ERROR_MAX_OTP_ATTEMPTS_EXCEEDED = "MAX_OTP_ATTEMPTS_EXCEEDED";

    /** Error code when submitted OTP does not match issued challenge. */
    public static final String ERROR_INVALID_OTP = "INVALID_OTP";

    /** Error code when property consent validation request is invalid. */
    public static final String ERROR_INVALID_CONSENT_VALIDATE_REQUEST = "INVALID_CONSENT_VALIDATE_REQUEST";

    /** Error code when consent validator dependency is missing or unavailable. */
    public static final String ERROR_CONSENT_VALIDATOR_UNAVAILABLE = "CONSENT_VALIDATOR_UNAVAILABLE";

    /** Error code when ownership category is missing. */
    public static final String ERROR_OWNERSHIP_CATEGORY_MANDATORY = "OWNERSHIP_CATEGORY_MANDATORY";

    /** Error code when property object is null. */
    public static final String ERROR_INVALID_PROPERTY = "INVALID_PROPERTY";

    /** Error code when municipal property has no registered owners. */
    public static final String ERROR_PROPERTY_HAS_NO_OWNERS = "PROPERTY_HAS_NO_OWNERS";

    /** Error code when property has reached maximum linking capacity. */
    public static final String ERROR_PROPERTY_ALREADY_LINKED = "PROPERTY_ALREADY_LINKED";

    /** Error code when registered property owner lacks mobile contact. */
    public static final String ERROR_OWNER_MOBILE_NOT_REGISTERED = "OWNER_MOBILE_NOT_REGISTERED";

    /** Error code when requested mobile number does not match registered owner. */
    public static final String ERROR_OWNER_MOBILE_MISMATCH = "OWNER_MOBILE_MISMATCH";

    /** Error code when rural property request payload is null or invalid. */
    public static final String ERROR_INVALID_PROPERTY_REQUEST = "INVALID_PROPERTY_REQUEST";

    /** Error code when authenticated caller UUID is missing in RequestInfo. */
    public static final String ERROR_CALLER_AUTHENTICATION_REQUIRED = "CALLER_AUTHENTICATION_REQUIRED";

    /** Error code when rural property mandatory location fields are missing. */
    public static final String ERROR_RURAL_PROPERTY_MANDATORY_FIELDS = "RURAL_PROPERTY_MANDATORY_FIELDS";

    /** Error code when property ID is mandatory for update or delete. */
    public static final String ERROR_PROPERTY_ID_MANDATORY = "PROPERTY_ID_MANDATORY";

    /** Error code when tenantId is mandatory for property mutations. */
    public static final String ERROR_TENANT_ID_MANDATORY = "TENANT_ID_MANDATORY";

    /** Error code when delete request is invalid. */
    public static final String ERROR_INVALID_DELETE_REQUEST = "INVALID_DELETE_REQUEST";

    /** Error code when rural property search criteria is empty. */
    public static final String ERROR_INVALID_SEARCH_CRITERIA = "INVALID_SEARCH_CRITERIA";

    /** Error code when property locality type is missing. */
    public static final String ERROR_LOCALITY_TYPE_MANDATORY = "LOCALITY_TYPE_MANDATORY";

    /** Error code when property ownership type is missing. */
    public static final String ERROR_OWNERSHIP_TYPE_MANDATORY = "OWNERSHIP_TYPE_MANDATORY";

    /** Error code when parameters are invalid. */
    public static final String ERROR_INVALID_PARAMETERS = "INVALID_PARAMETERS";

    /** Error code when familyId is missing on property. */
    public static final String ERROR_FAMILY_ID_MISSING = "FAMILY_ID_MISSING";

    /** Error code when family cannot be resolved for a citizen. */
    public static final String ERROR_FAMILY_RESOLUTION_FAILED = "FAMILY_RESOLUTION_FAILED";

    /** Error code when family has no members. */
    public static final String ERROR_NO_MEMBERS_FOUND = "NO_MEMBERS_FOUND";

    /** Error code when member identifier is mandatory. */
    public static final String ERROR_MEMBER_IDENTIFIER_MANDATORY = "MEMBER_IDENTIFIER_MANDATORY";

    /** Error code when search criteria for property service is invalid. */
    public static final String ERROR_INVALID_PROPERTY_SEARCH_CRITERIA = "INVALID_PROPERTY_SEARCH_CRITERIA";

    /** Error code when property service configuration is missing. */
    public static final String ERROR_PROPERTY_SERVICE_CONFIG_MISSING = "PROPERTY_SERVICE_CONFIG_MISSING";

    /** Error code when remote property retrieval fails. */
    public static final String ERROR_PROPERTY_FETCH_FAILED = "PROPERTY_FETCH_FAILED";

    // Property Validation Messages
    /** Message when tenantId and propertyId are mandatory for sending OTP. */
    public static final String MSG_INVALID_PROPERTY_OTP_REQUEST = "Both tenantId and propertyId are mandatory to send property OTP";

    /** Message when rate limit is exceeded for property OTP dispatch. */
    public static final String MSG_OTP_RATE_LIMIT_EXCEEDED_PROPERTY = "Maximum OTP dispatch attempts exceeded for this property. Please wait before retrying.";

    /** Generic message when rate limit is exceeded for OTP dispatch. */
    public static final String MSG_OTP_RATE_LIMIT_EXCEEDED_GENERIC = "Maximum OTP dispatch attempts exceeded. Please try again later.";

    /** Message prefix when municipal property is not found. */
    public static final String MSG_NO_MUNICIPAL_PROPERTY_FOUND_PREFIX = "No municipal property found matching ID: ";

    /** Message prefix when OTP dispatch fails. */
    public static final String MSG_OTP_DISPATCH_FAILED_PREFIX = "Unable to send OTP to property owner: ";

    /** Message when property OTP TTL configuration is missing. */
    public static final String MSG_CONFIG_PROPERTY_OTP_TTL_MANDATORY = "Configuration property.otp.reference.ttl.ms is mandatory and must be configured";

    /** Message when property OTP verify max attempts configuration is missing. */
    public static final String MSG_CONFIG_PROPERTY_OTP_MAX_ATTEMPTS_MANDATORY = "Configuration property.otp.verify.max.attempts is mandatory and must be configured";

    /** Message when property consent token TTL configuration is missing. */
    public static final String MSG_CONFIG_PROPERTY_CONSENT_TTL_MANDATORY = "Configuration property.consent.token.ttl.ms is mandatory and must be configured";

    /** Message on successful property OTP dispatch. */
    public static final String MSG_OTP_SENT_SUCCESS_TO_OWNER = "OTP sent successfully to registered property owner";

    /** Message when mandatory verify parameters are missing. */
    public static final String MSG_INVALID_OTP_VERIFY_REQUEST = "propertyId, referenceId, and otp are mandatory to verify property OTP";

    /** Message when OTP challenge session is expired or not found. */
    public static final String MSG_INVALID_OTP_SESSION = "OTP verification session expired or not found. Please request a new OTP.";

    /** Message when maximum OTP attempts are exhausted. */
    public static final String MSG_MAX_OTP_ATTEMPTS_EXCEEDED = "Maximum OTP verification attempts exceeded. Session invalidated.";

    /** Message when incorrect OTP is entered. */
    public static final String MSG_INVALID_OTP = "Incorrect OTP entered. Please try again.";

    /** Message on successful property ownership verification. */
    public static final String MSG_PROPERTY_OWNERSHIP_VERIFIED_SUCCESS = "Property ownership successfully verified";

    /** Message when consent validation property ID is missing. */
    public static final String MSG_PROPERTY_ID_MANDATORY = "propertyId is mandatory";

    /** Message when consent token is valid. */
    public static final String MSG_CONSENT_TOKEN_VALID = "Consent token is valid and unexpired";

    /** Message when consent token is invalid. */
    public static final String MSG_CONSENT_TOKEN_INVALID = "Consent token is invalid, expired, or does not match property";

    /** Message when consent validator service is unavailable. */
    public static final String MSG_CONSENT_VALIDATOR_UNAVAILABLE = "Urban property consent validator is required but not available";

    /** Message when ownership category is mandatory. */
    public static final String MSG_OWNERSHIP_CATEGORY_MANDATORY = "Property ownership category is mandatory and cannot be null or blank";

    /** Message when property info is null. */
    public static final String MSG_INVALID_PROPERTY_INFO = "Property information cannot be null";

    /** Message prefix when property has no registered owners. */
    public static final String MSG_PROPERTY_HAS_NO_OWNERS_PREFIX = "No registered owners found for property: ";

    /** Message prefix when property is already fully linked. */
    public static final String MSG_PROPERTY_ALREADY_LINKED_PREFIX = "Property ";

    /** Message suffix when property is already fully linked. */
    public static final String MSG_PROPERTY_ALREADY_LINKED_SUFFIX = " is already linked to maximum permitted family units";

    /** Message when single owner has no registered mobile number. */
    public static final String MSG_SINGLE_OWNER_NO_MOBILE = "The registered owner of this property does not have a valid mobile number in municipal records";

    /** Message when no co-owners have a registered mobile number. */
    public static final String MSG_CO_OWNERS_NO_MOBILE = "None of the registered co-owners have a valid mobile number in municipal records";

    /** Message when provided mobile number does not match registered owner. */
    public static final String MSG_OWNER_MOBILE_MISMATCH = "The provided mobile number does not match any registered owner of this property";

    /** Message when request payload is null. */
    public static final String MSG_INVALID_PROPERTY_REQUEST_NULL = "Request payload cannot be null";

    /** Message when property details are null. */
    public static final String MSG_INVALID_PROPERTY_DETAILS_NULL = "Property details cannot be null";

    /** Message when caller authentication is required. */
    public static final String MSG_CALLER_AUTHENTICATION_REQUIRED = "Authenticated caller user UUID in RequestInfo is mandatory";

    /** Message when rural property mandatory location fields are missing. */
    public static final String MSG_RURAL_PROPERTY_MANDATORY_FIELDS = "Gram Panchayat, Village name, and Tenant ID are mandatory for rural property declarations";

    /** Message when property ID is mandatory for update. */
    public static final String MSG_PROPERTY_ID_MANDATORY_UPDATE = "Property ID is mandatory for update operations";

    /** Message when tenantId is mandatory for update. */
    public static final String MSG_TENANT_ID_MANDATORY_UPDATE = "Tenant ID is mandatory for update operations";

    /** Message when tenantId is mandatory for property search. */
    public static final String MSG_TENANT_ID_MANDATORY_SEARCH = "Tenant ID is mandatory for property search";

    /** Message when property ID is mandatory for delete. */
    public static final String MSG_PROPERTY_ID_MANDATORY_DELETE = "Property ID is mandatory for delete operations";

    /** Message when tenantId is mandatory for delete. */
    public static final String MSG_TENANT_ID_MANDATORY_DELETE = "Tenant ID is mandatory for delete operations";

    /** Message when search criteria is empty. */
    public static final String MSG_INVALID_SEARCH_CRITERIA = "At least one search filter must be specified";

    /** Message when localityType is mandatory. */
    public static final String MSG_LOCALITY_TYPE_MANDATORY_DETAIL = "localityType is mandatory and cannot be null or blank";

    /** Message when ownershipType is mandatory. */
    public static final String MSG_OWNERSHIP_TYPE_MANDATORY_DETAIL = "ownershipType is mandatory and cannot be null or blank";

    /** Message prefix when rural property is not found in family. */
    public static final String MSG_RURAL_PROPERTY_NOT_FOUND_IN_FAMILY_PREFIX = "Rural property with ID ";

    /** Message middle part when rural property is not found in family. */
    public static final String MSG_RURAL_PROPERTY_NOT_FOUND_IN_FAMILY_MIDDLE = " not found in family ";

    /** Message when propertyId and tenantId are mandatory. */
    public static final String MSG_PROPERTY_ID_TENANT_ID_MANDATORY = "propertyId and tenantId are mandatory";

    /** Message when property is not linked to any family unit. */
    public static final String MSG_FAMILY_ID_MISSING_PROPERTY = "Property is not linked to any family unit";

    /** Message prefix when family is not found with ID. */
    public static final String MSG_FAMILY_NOT_FOUND_WITH_ID_PREFIX = "Family not found matching ID: ";

    /** Message prefix when family resolution fails. */
    public static final String MSG_FAMILY_RESOLUTION_FAILED_PREFIX = "Unable to resolve active family unit for citizen ";

    /** Message suffix when family resolution fails. */
    public static final String MSG_FAMILY_RESOLUTION_FAILED_SUFFIX = ". Provide explicit familyId or verify member registration.";

    /** Message when family contains no active members. */
    public static final String MSG_NO_MEMBERS_FOUND = "Family contains no active members";

    /** Message when member identifier is mandatory. */
    public static final String MSG_MEMBER_IDENTIFIER_MANDATORY = "Either memberId or userUuid must be provided to associate property";

    /** Message prefix when member is not found in family. */
    public static final String MSG_MEMBER_NOT_FOUND_MATCHING_PREFIX = "No member found matching provided userUuid or memberId in family ";

    /** Message when tenantId and propertyId are mandatory to search property. */
    public static final String MSG_INVALID_PROPERTY_SEARCH_CRITERIA = "Both tenantId and propertyId are mandatory to search property";

    /** Message when property tax service configuration is missing. */
    public static final String MSG_PROPERTY_SERVICE_CONFIG_MISSING = "Property tax service configuration is missing";

    /** Message prefix when property fetch from remote service fails. */
    public static final String MSG_PROPERTY_FETCH_FAILED_PREFIX = "Failed to retrieve property details from property tax service: ";
}
