package com.academic.erp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Authenticates application API requests exclusively from server-issued bearer tokens.
 *
 * Google OAuth uses an HTTP session during the browser redirect/callback flow. That
 * OAuth2User must never be mistaken for this application's API principal. Therefore,
 * every /api/** request starts with an empty SecurityContext and only a valid bearer
 * token can populate it.
 */
@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokenService;

    public TokenAuthenticationFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        if (isApiRequest(request)) {
            // Do not inherit OAuth2/session authentication for REST API calls.
            SecurityContext apiContext = SecurityContextHolder.createEmptyContext();

            String header = request.getHeader("Authorization");
            if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
                String token = header.substring(7).trim();
                tokenService.findSession(token).ifPresent(session -> {
                    ApplicationUserPrincipal principal = new ApplicationUserPrincipal(
                        session.principalName(),
                        session.email(),
                        session.displayName(),
                        session.role()
                    );

                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            principal.getAuthorities()
                        );
                    authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    apiContext.setAuthentication(authentication);
                });
            }

            // A missing, malformed, expired, or unknown token leaves the API anonymous.
            // Authorization rules then return 401 instead of falling back to the OAuth session.
            SecurityContextHolder.setContext(apiContext);
        }

        filterChain.doFilter(request, response);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String path = request.getServletPath();
        return path != null && (path.equals("/api") || path.startsWith("/api/"));
    }
}
