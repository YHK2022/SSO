package tz.go.uaa.application.response;

public class MessageLabel {

    //success
    public static final String SUCCESS = "success.message";
    public static final String VALIDATION_SUCCESS = "success.validation";

    //validation errors
    public static final String REQUIRED_ERROR = "validation.required";
    public static final String INVALID_CREDENTIALS = "validation.invalid_credentials";
    public static final String INVALID_DATE = "validation.invalid_date_format";
    public static final String INVALID_DATA = "validation.invalid_data";
    public static final String INACTIVE_INSTITUTION = "validation.institution_is_not_active";
    public static final String ACCOUNT_LOCKED = "validation.account_locked";
    public static final String ACCOUNT_LOCKED_WITH_TIMER= "validation.account_locked_with_timer";
    public static final String WRONG_OLD_PASSWORD = "validation.wrong_old_password";
    public static final String WEAK_PASSWORD = "validation.weak_password";
    public static final String PASS_FAILED_ACCOUNT_INACTIVE_OR_LOCKED = "validation.pass_reset_failed_account_inactive_or_locked";
    public static final String RECIPIENT_REQUIRED = "validation.recipient_is_required";
    public static final String OPERATION_NOT_ALLOWED_FOR_YOUR_OWN_ACCOUNT = "failure.cant_update_your_own_info";

    //failures
    public static final String MY_DETAILS_FAILURE = "error.my_details_failure";
    public static final String SAVING_ENTITY_FAILURE = "error.saving_entity_failure";
    public static final String NOT_FOUND = "error.not_found_failure";


    public static final String DATA_NOT_FOUND = "failure.no_record_found";
    public static final String DATA_ALREADY_USED = "failure.data_already_used";
    public static final String DUPLICATE_DATA = "failure.duplicate_data";
    public static final String ALREADY_DECIDED = "failure.already_decided";

    public static final String UNAUTHORISED = "failure.unauthorised";

    public static final String OPERATION_NOT_ALLOWED = "failure.operation_not_allowed";
    public static final String FAILED = "failure.operation_failed";
    public static final String INVALID_TOKEN = "failure.invalid_token";

    //exception
    public static final String EXCEPTION = "error.exception";

    //entities
    public static final String INSTITUTION = "entity.institution";
    public static final String SECTOR = "entity.sector";
    public static final String LDAP_SERVER = "entity.ldapserver";

}