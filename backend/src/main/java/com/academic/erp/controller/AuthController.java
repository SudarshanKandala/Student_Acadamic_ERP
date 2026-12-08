package com.academic.erp.controller;

import com.academic.erp.dto.FacultySummaryResponse;
import com.academic.erp.dto.LoginRequest;
import com.academic.erp.dto.LoginResponse;
import com.academic.erp.exception.ApiException;
import com.academic.erp.oauth.OAuthCodeExchangeRequest;
import com.academic.erp.security.ApplicationUserPrincipal;
import com.academic.erp.security.TokenService;
import com.academic.erp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/oauth/exchange")
    public LoginResponse exchangeOAuthCode(@Valid @RequestBody OAuthCodeExchangeRequest request) {
        return authService.exchangeOAuthCode(request.code());
    }

    @GetMapping("/me")
    public FacultySummaryResponse me(Authentication authentication) {
        if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof ApplicationUserPrincipal principal)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "A valid application bearer token is required");
        }
        return authService.getSummary(principal);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @RequestHeader(name = "Authorization", required = false) String authorization
    ) {
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            tokenService.revoke(authorization.substring(7).trim());
        }
        return ResponseEntity.noContent().build();
    }
}
