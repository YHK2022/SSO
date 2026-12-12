package tz.go.uaa.application.enums;

public enum Oauth2ClientPermission {
    ROLE_TRUSTED_CLIENT,
    ROLE_TRUSTED_CLIENT_PUBLIC,
    ROLE_TRUSTED_CLIENT_FOR_EXT_SYSTEM;

    private Oauth2ClientPermission() {
    }
}