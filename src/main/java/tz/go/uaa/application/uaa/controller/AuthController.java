package tz.go.uaa.application.uaa.controller;


import org.springframework.http.HttpStatus;
import tz.go.uaa.application.uaa.dto.ForgotPasswordRequest;
import tz.go.uaa.application.uaa.dto.ResetPasswordRequest;
import tz.go.uaa.application.uaa.dto.UserLoginDto;
import tz.go.uaa.application.uaa.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getToken(@RequestBody @Valid UserLoginDto loginDto, HttpServletRequest request) {
        return authService.getToken(loginDto, request);
    }

    @PostMapping(value = "/auth/logout", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> revokeToken(@RequestParam @NotBlank String accessToken, HttpServletRequest request) {
        return authService.revokeToken(accessToken, request);
    }

    @PostMapping(value = "auth/oauth2/introspect", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> tokenIntrospection(@RequestParam @NotBlank String token, HttpServletRequest request) {
        return authService.tokenIntrospection(token, request);
    }

    @GetMapping(value = "/auth/user-info", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getLoggedInUserInfo(@AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        return authService.getLoggedInUserInfo(principal);
    }

    @PostMapping("/auth/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody  @Valid ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/auth/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody  @Valid ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @GetMapping("/auth/test")
    public ResponseEntity<String> testEndpoint() {
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
