
package com.academic.erp.oauth;

import com.academic.erp.entity.FacultyEntity;
import com.academic.erp.exception.ApiException;
import com.academic.erp.repository.FacultyRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class GoogleOAuthLoginSuccessHandler
        implements AuthenticationSuccessHandler {

    private final FacultyRepository facultyRepository;
    private final OAuthLoginCodeService codeService;

    private final String adminEmail;
    private final String frontendCallbackUrl;

    public GoogleOAuthLoginSuccessHandler(
            FacultyRepository facultyRepository,
            OAuthLoginCodeService codeService,
            @Value("${app.oauth2.admin-email:}") String adminEmail,
            @Value("${app.oauth2.frontend-callback-url}") String frontendCallbackUrl
    ) {
        this.facultyRepository = facultyRepository;
        this.codeService = codeService;
        this.adminEmail = normalize(adminEmail);
        this.frontendCallbackUrl = frontendCallbackUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        // 1. Validate the Google authentication principal.
        if (authentication == null
                || !(authentication.getPrincipal() instanceof OAuth2User googleUser)) {

            redirectError(response, "unsupported_google_profile");
            return;
        }

        // 2. Extract the Google email.
        String email = normalize(googleUser.getAttribute("email"));

        // 3. Only accept verified Google email addresses.
        Object verifiedValue = googleUser.getAttribute("email_verified");

        boolean emailVerified =
                Boolean.TRUE.equals(verifiedValue)
                        || "true".equalsIgnoreCase(String.valueOf(verifiedValue));

        if (email.isBlank() || !emailVerified) {
            redirectError(response, "verified_google_email_required");
            return;
        }

        // 4. Get the display name from Google.
        String displayName = googleUser.getAttribute("name");

        if (displayName == null || displayName.isBlank()) {
            displayName = email;
        }

        OAuthLoginCodeService.LoginIdentity identity;

        // 5. Resolve ADMIN independently.
        if (!adminEmail.isBlank() && email.equals(adminEmail)) {

            // Prevent the same email from being both ADMIN and faculty.
            boolean isAlsoFaculty =
                    facultyRepository.findByEmailIgnoreCase(email).isPresent();

            if (isAlsoFaculty) {
                redirectError(response, "admin_email_conflicts_with_faculty");
                return;
            }

            identity = new OAuthLoginCodeService.LoginIdentity(
                    email,
                    "ADMIN",
                    email,
                    displayName
            );

        } else {

            // 6. Resolve faculty dynamically from the MySQL employees table.
            // No individual faculty email needs to be hardcoded in YAML.

            FacultyEntity faculty = facultyRepository
                    .findByEmailIgnoreCase(email)
                    .filter(FacultyEntity::isActive)
                    .orElse(null);

            if (faculty == null) {
                redirectError(response, "google_account_not_authorized");
                return;
            }

            // 7. All active faculty members receive NORMAL_USER.
            identity = new OAuthLoginCodeService.LoginIdentity(
                    faculty.getEmployeeId(),
                    "NORMAL_USER",
                    faculty.getEmail(),
                    faculty.getFullName()
            );
        }

        // 8. Generate a short-lived, one-time application login code.
        String code = codeService.issue(identity);

        // 9. Redirect to React with the one-time code.
        String separator = frontendCallbackUrl.contains("?") ? "&" : "?";

        String redirectUrl = frontendCallbackUrl
                + separator
                + "code="
                + URLEncoder.encode(code, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }

    /**
     * Redirects unsuccessful Google authentication attempts
     * to the frontend with a descriptive error code.
     */
    private void redirectError(
            HttpServletResponse response,
            String reason
    ) throws IOException {

        String separator = frontendCallbackUrl.contains("?") ? "&" : "?";

        String redirectUrl = frontendCallbackUrl
                + separator
                + "oauthError="
                + URLEncoder.encode(reason, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }

    /**
     * Normalizes email addresses for case-insensitive comparison.
     */
    private static String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }
}
