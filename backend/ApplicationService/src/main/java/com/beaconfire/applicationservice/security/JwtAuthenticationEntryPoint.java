package com.beaconfire.applicationservice.security;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Write a JSON response body if desired
        response.setContentType("application/json");
        response.getWriter().write(
                "{ \"timestamp\":\"" + Instant.now().toString() + "\","
                        + "\"message\":\"" + authException.getMessage() + "\","
                        + "\"details\":\"" + request.getRequestURI() + "\"}"
        );
    }
}
