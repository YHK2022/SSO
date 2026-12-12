package tz.go.uaa.application.config.exception;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.Instant;


public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        String jsonResponse = String.format("""
                    {
                      "errors": [
                        {
                          "code": "401",
                          "timestamp":"%s",
                          "message": "Full Authentication is required",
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
