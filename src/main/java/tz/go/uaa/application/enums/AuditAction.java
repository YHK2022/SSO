package tz.go.uaa.application.enums;

public enum AuditAction {
    LOGIN,
    LOGOUT,
    CREATE,
    UPDATE,
    DELETE,
    RESET_PASSWORD,
    CHANGE_PASSWORD,
    VERIFY_EMAIL,
    VERIFY_PHONE_NUMBER,
    VIEW,
    FETCH,
    ACTIVATE,
    DEACTIVATE,
    ASSIGN_PERMISSION,
    ASSIGN_ROLE,
    LOCK_USER,
    UNLOCK_USER;

    AuditAction() {
    }
}