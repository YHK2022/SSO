package tz.go.uaa.application.config.exception;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.time.Instant;


public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        String jsonResponse = String.format("""
                    {
                      "errors": [
                        {
                          "code": "401",
                          "timestamp":"%s",
                          "message": "Access is denied, Token expired, or You are not allowed to access this resource",
                          "locations": null,
                          "path": "%s"
                        }
                      ],
                      "data": null
                    }
                    """, Instant.now().toString(), request.getRequestURI());
        response.getWriter().write(jsonResponse);
    }
}
