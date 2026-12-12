package tz.go.uaa.application.utils;

public final class MessageTemplates {

    public final static String accountCreationEmailSubject = "Account Activation";
    public final static String gmsUserAccountCreationEmail =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We are pleased to inform you that your '$systemName' account with $email has been successfully created. <br>
                    You can now access all the features and services available to registered users based on assigned privileges.
                    To get started, please log in using your Government Mail System credentials (username & password) at <a href="$loginURL">Login</a>. <br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz</b>
            """;

    public final static String nonGmsUserAccountCreationEmail =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We are pleased to inform you that your '$systemName' account with $email has been successfully created. <br>
                    You can now access all the features and services available to registered users based on assigned privileges.
                    To get started, please activate and set password for your account using this <a href="$resetLink">Activation Link</a>, and then Login at <a href="$loginURL">Login</a>. <br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz</b>
            """;

    public final static String accountCreationSMS = "Dear $fullName, your '$systemName' account has been successfully created. We've sent more details on your Email $email. Regards";

    public final static String accountLockedSubject = "$systemName Account Locked";
    public final static String accountLocked = """
                    Dear <b>$fullName</b>, <br><br>
                    For security, your '$systemName' account with username $email has been locked for $lockTime minutes after several unsuccessful login attempts.
            """;

    public final static String adminLockUserAccountSubject = "$systemName Account Lock";
    public final static String adminLockUserAccount =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We would like to inform you that your account with username $email has been locked. <br>
                    If you believe this action was taken in error please contact the support team at <b>support@gov.go.tz</b>. <br>
                    Your account will remain locked until further notice.
            """;

    public final static String adminUnLockUserAccountSubject = "$systemName Account Reactivation";
    public final static String adminUnLockGmsUserAccount =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We are pleased to inform you that your '$systemName' account with username, <b>$email</b> has been successfully unlocked. You can now access all the features and services available to registered users based on assigned privileges.
                    Please log in using your Government Mail System credentials (username & password) at <a href="$loginURL">Login</a>.<br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz.</b>
            """;
    public final static String adminUnLockNonGmsUserAccount =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We are pleased to inform you that your '$systemName' account with username, <b>$email</b> has been successfully unlocked. You can now access all the features and services available to registered users based on assigned privileges.
                    Please log in using your credentials (username & password) at <a href="$loginURL">Login</a>.<br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz.</b>
            """;

    public final static String accountPasswordChangedSubject = "$systemName Account Password Changed";
    public final static String accountPasswordChangedMessage = "Dear $fullName, your '$systemName' Account's Password has been changed successfully.";

    public final static String accountPasswordResetSubject = "$systemName Account Password Reset Request";
    public final static String accountPasswordResetMessage =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We received a password reset request for your '$systemName' account with username, <b>$email</b>, use this <b><a href="$passwordReset">Password reset Link</a></b> to complete your request.<br>
                    Note: This reset Link will expire in $resetLinkExpireTime. <br>
                    If you didn't make this request, no action is required, just ignore this email. <br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz.</b>
            """;

    public final static String accountPasswordResetSuccessSubject = "$systemName Account Password Reset Successfully";
    public final static String accountPasswordResetSuccessMessage =
            """
                    Dear <b>$fullName</b>, <br><br>
                    You've successfully reset your '$systemName' account's password.<br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz.</b>
            """;

    public final static String accountPasswordResetNotSupportedMessage =
            """
                    Dear <b>$fullName</b>, <br><br>
                    We received a password reset request for your '$systemName' account with username, <b>$email</b>, however we don't support this feature for users using GMS as their means to Login.<br>
                    If you wish to change your password, change it on GMS. <br>
                    If you didn't make this request, no action is required, just ignore this email. <br>
                    If you encounter any issues or have any questions, feel free to contact the support team at <b>support@gov.go.tz.</b>
            """;

    public final static String accountActivationUsingOTPSMS =
            """
                    Ndugu $fullName, tumia OTP $otp kuhuisha akaunti yako ya '$systemName'.
            """;

    public final static String accountResetPassUsingOTPSMS =
            """
                    Ndugu $fullName, tumia OTP $otp kuhuisha nywila ya akaunti yako ya '$systemName'.
            """;

    public final static String accountActivationUsingOTPEmail =
            """
                    Dear <b>$fullName</b>, <br><br>
                    Use this $otp OTP to activate your '$systemName' account.<br>
            """;

}
