package com.academic.erp.controller;

import com.academic.erp.exception.ApiException;
import com.academic.erp.security.TokenService;
import com.academic.erp.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class AuthControllerTest {

    @Test
    void meReturnsUnauthorizedForMissingAuthenticationInsteadOfNullPointerException() {
        AuthController controller = new AuthController(mock(AuthService.class), mock(TokenService.class));

        ApiException exception = assertThrows(ApiException.class, () -> controller.me(null));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }

    @Test
    void meRejectsGooglePrincipalUntilExchangedForApplicationBearerPrincipal() {
        AuthController controller = new AuthController(mock(AuthService.class), mock(TokenService.class));
        var googleSessionAuthentication = UsernamePasswordAuthenticationToken.authenticated(
            "google-oauth-user", null, List.of()
        );

        ApiException exception = assertThrows(
            ApiException.class,
            () -> controller.me(googleSessionAuthentication)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }
}
