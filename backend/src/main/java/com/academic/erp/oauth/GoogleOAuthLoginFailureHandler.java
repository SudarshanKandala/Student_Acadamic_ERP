package com.academic.erp.oauth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class GoogleOAuthLoginFailureHandler implements AuthenticationFailureHandler {
    private final String frontendCallbackUrl;

    public GoogleOAuthLoginFailureHandler(
        @Value("${app.oauth2.frontend-callback-url}") String frontendCallbackUrl
    ) {
        this.frontendCallbackUrl = frontendCallbackUrl;
    }

    @Override
    public void onAuthenticationFailure(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException, ServletException {
        String target = frontendCallbackUrl + (frontendCallbackUrl.contains("?") ? "&" : "?")
            + "oauthError=" + URLEncoder.encode("google_oauth_failed", StandardCharsets.UTF_8);
        response.sendRedirect(target);
    }
}
