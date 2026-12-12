package tz.go.uaa.application.uaa.service;

import tz.go.uaa.application.config.CustomOpaqueTokenIntrospector;
import tz.go.uaa.application.uaa.dto.ForgotPasswordRequest;
import tz.go.uaa.application.uaa.dto.ResetPasswordRequest;
import tz.go.uaa.application.uaa.dto.UserLoginDto;
import tz.go.uaa.application.response.Response;
import tz.go.uaa.application.response.ResponseCode;
import tz.go.uaa.application.utils.UtilFunctionality;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;


@RequiredArgsConstructor
@Slf4j
@Service
public class AuthService {

    private final CustomOpaqueTokenIntrospector customOpaqueTokenIntrospector;
    private final UserAuthService userAuthService;
    private final UserAccountService userAccountService;

    public ResponseEntity<?> getToken(@RequestBody UserLoginDto loginDto, HttpServletRequest request) {
        String message = null;
        try {
            String clientIpAddress = UtilFunctionality.getClientIpAddress(request);
            log.info("User {} is trying to login from ip={}", loginDto.getUsername(), clientIpAddress);

            return ResponseEntity.ok(userAuthService.authenticate(loginDto.getUsername(), loginDto.getPassword()));
        } catch (LockedException | BadCredentialsException ex) {
            message = ex.getMessage();
        } catch (Exception e) {
            log.error("[getToken] :: Error on Login {}", e.getMessage(), e);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(message);
    }

    public ResponseEntity<?> revokeToken(@RequestParam String accessToken, HttpServletRequest request) {
        String message = "Error occurred during Logout, try again";
        try {
            String clientIpAddress = UtilFunctionality.getClientIpAddress(request);
            log.info("User with token {} is trying to logout from ip={}", accessToken, clientIpAddress);

            return ResponseEntity.ok(userAuthService.revokeToken(accessToken));
        } catch (Exception e) {
            log.error("[revokeToken] :: Error on Logout {}", e.getMessage(), e);
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(message);
    }

    public Map<String, Object> tokenIntrospection(@RequestParam String token, HttpServletRequest request) {
        try {
            String clientIpAddress = UtilFunctionality.getClientIpAddress(request);

            if (token == null && request.getHeader("Authorization") != null) {
                token = request.getHeader("Authorization").substring("Bearer ".length());
            }
            log.info("[TokenIntrospection] :: ClientIP={} token={}", clientIpAddress, token);
            OAuth2AuthenticatedPrincipal principal = customOpaqueTokenIntrospector.introspect(token);
            return Map.of("principal", principal);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return Map.of("active", false);
    }

    public ResponseEntity<?> getLoggedInUserInfo(@AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        try {
            return ResponseEntity.ok(principal);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User details not found");
    }

    public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        Response<String> resetToken = userAccountService.forgotPasswordRequest(request);
        return resetToken != null && !resetToken.getCode().equals(ResponseCode.FAILURE)
                ? ResponseEntity.ok("If an account with that username exists, a password reset link has been sent.")
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Forgot password request failed, Try again later.");
    }

    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        Response<Boolean> response = userAccountService.resetPassword(request);
        String message = response != null && response.getMessage() != null ? response.getMessage() : "Password reset failed, try again or contact support";
        return response != null && response.getData() != null && response.getData() ?
                ResponseEntity.ok("Password has been reset successfully. Please log in with your new password.") :
                ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }
}
