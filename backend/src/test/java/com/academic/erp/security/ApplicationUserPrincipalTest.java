package com.academic.erp.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApplicationUserPrincipalTest {
    @Test
    void implementsSpringSecurityJavaBeanUsernameContract() {
        ApplicationUserPrincipal principal = new ApplicationUserPrincipal(
            "FAC1001", "faculty@example.edu", "Faculty User", "NORMAL_USER"
        );

        assertEquals("FAC1001", principal.username());
        assertEquals("FAC1001", principal.getUsername());
    }
}
