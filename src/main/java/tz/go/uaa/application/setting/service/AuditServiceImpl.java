package tz.go.uaa.application.setting.service;

import tz.go.uaa.application.config.loggedUser.LoggedInUserService;
import tz.go.uaa.application.config.loggedUser.LoggedUserDetails;
import tz.go.uaa.application.entity.AuditTrail;
import tz.go.uaa.application.entity.UserAccount;
import tz.go.uaa.application.enums.AppModule;
import tz.go.uaa.application.enums.AuditAction;
import tz.go.uaa.application.setting.repository.AuditTrailRepository;
import tz.go.uaa.application.utils.UtilFunctionality;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final LoggedInUserService loggedInUser;
    private final AuditTrailRepository auditTrailRepository;

    @Override
    public void saveAudit(AppModule appModule, AuditAction action, String title, String content) {
        try {
            HttpServletRequest request = getCurrentHttpRequest();
            String ipAddress = request != null ? UtilFunctionality.getClientIpAddress(request) : null;
            String userAgent = getUserAgent(request);
            UserAccount loggedInUser = Optional.ofNullable(this.loggedInUser.getLoggedInUser()).map(LoggedUserDetails::getUserAccount).orElse(null);

            AuditTrail auditTrail = new AuditTrail();
            auditTrail.setCreatedBy(loggedInUser != null ? loggedInUser.getId() : null);
            auditTrail.setUsername(loggedInUser != null ? loggedInUser.getUsername() : "N/A");
            auditTrail.setInstitutionId(loggedInUser != null && loggedInUser.getInstitution() != null ? loggedInUser.getInstitution().getId() : null);
            auditTrail.setModule(appModule);
            auditTrail.setAction(action);
            auditTrail.setTitle(title);
            auditTrail.setContent(content);
            auditTrail.setIpAddress(ipAddress);
            auditTrail.setUserAgent(userAgent);

            auditTrailRepository.save(auditTrail);
        } catch (Exception exception) {
            log.error("Audit trail could not be saved: {}", exception.getMessage(), exception);
        }
    }

    private HttpServletRequest getCurrentHttpRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return (attrs != null) ? attrs.getRequest() : null;
    }

    private String getUserAgent(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        return request.getHeader("User-Agent");
    }
}

