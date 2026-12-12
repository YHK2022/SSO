package tz.go.uaa.application.uaa.controller;


import tz.go.uaa.application.uaa.service.Oauth2ClientService;
import tz.go.uaa.application.utils.UtilFunctionality;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController(value = "oauth2")
public class Oauth2Controller {

    private final Oauth2ClientService oauth2ClientService;

    @PreAuthorize("hasRole('ROLE_OAUTH2_CLIENT_GENERATE_SECRETE')")
    @PostMapping(value = "/client/regenerate-secrete", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> reGenerateOauth2ClientSecrete(@RequestParam String id, HttpServletRequest request) {
        String clientIpAddress = UtilFunctionality.getClientIpAddress(request);
        log.info("[reGenerateOauth2ClientSecrete] :: Request ID {} from ip={}", request.getRequestId(), clientIpAddress);
        return oauth2ClientService.reGenerateOauth2ClientSecrete(id);
    }

    @PreAuthorize("hasRole('ROLE_OAUTH2_CLIENT_CREATE')")
    @PostMapping(value = "/client", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> generateOauth2Client(HttpServletRequest request) {
        String clientIpAddress = UtilFunctionality.getClientIpAddress(request);
        log.info("[generateOauth2Client] :: Request ID {} from ip={}", request.getRequestId(), clientIpAddress);
        return oauth2ClientService.generateOauth2Client();
    }

    @PreAuthorize("hasAnyRole('ROLE_TRUSTED_CLIENT_PUBLIC','ROLE_OAUTH2_CLIENT_VIEW')")
    @GetMapping(value = "/client", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getOauth2Client(@RequestParam String id, HttpServletRequest request) {
        String clientIpAddress = UtilFunctionality.getClientIpAddress(request);
        log.info("[getOauth2Client] :: Request ID {} from ip={}", request.getRequestId(), clientIpAddress);
        return oauth2ClientService.findRegisteredClient(id);
    }
}
