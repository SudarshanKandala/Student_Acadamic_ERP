package com.academic.erp.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

class TokenAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validBearerTokenReplacesExistingOauthSessionPrincipalForApiRequest() throws Exception {
        TokenService tokenService = new TokenService(8);
        TokenService.TokenSession session = tokenService.create(
            "FAC1001", "NORMAL_USER", "faculty@example.edu", "Faculty User"
        );
        TokenAuthenticationFilter filter = new TokenAuthenticationFilter(tokenService);

        // Simulate an OAuth2 principal left in the HTTP session after Google callback.
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("oauth2-user", null, java.util.List.of())
        );

        MockHttpServletRequest request = apiRequest("/api/auth/me");
        request.addHeader("Authorization", "Bearer " + session.token());
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        Authentication result = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(result);
        assertInstanceOf(ApplicationUserPrincipal.class, result.getPrincipal());
        ApplicationUserPrincipal principal = (ApplicationUserPrincipal) result.getPrincipal();
        assertEquals("FAC1001", principal.username());
        assertEquals("NORMAL_USER", principal.role());
        assertTrue(result.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_NORMAL_USER")));
    }

    @Test
    void missingBearerTokenDoesNotReuseOauthSessionPrincipalForApiRequest() throws Exception {
        TokenAuthenticationFilter filter = new TokenAuthenticationFilter(new TokenService(8));
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("oauth2-user", null, java.util.List.of())
        );

        filter.doFilter(apiRequest("/api/auth/me"), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void invalidBearerTokenDoesNotFallBackToOauthSessionPrincipal() throws Exception {
        TokenAuthenticationFilter filter = new TokenAuthenticationFilter(new TokenService(8));
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("oauth2-user", null, java.util.List.of())
        );
        MockHttpServletRequest request = apiRequest("/api/auth/me");
        request.addHeader("Authorization", "Bearer definitely-not-a-token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void oauthCallbackRequestRetainsSessionAuthentication() throws Exception {
        TokenAuthenticationFilter filter = new TokenAuthenticationFilter(new TokenService(8));
        Authentication oauthAuthentication = UsernamePasswordAuthenticationToken.authenticated(
            "oauth2-user", null, java.util.List.of()
        );
        SecurityContextHolder.getContext().setAuthentication(oauthAuthentication);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/login/oauth2/code/google");
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertSame(oauthAuthentication, SecurityContextHolder.getContext().getAuthentication());
    }

    private MockHttpServletRequest apiRequest(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath(path);
        return request;
    }
}
