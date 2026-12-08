package com.academic.erp.service;

import com.academic.erp.dto.FacultySummaryResponse;
import com.academic.erp.dto.LoginRequest;
import com.academic.erp.dto.LoginResponse;
import com.academic.erp.entity.FacultyEntity;
import com.academic.erp.exception.ApiException;
import com.academic.erp.oauth.OAuthLoginCodeService;
import com.academic.erp.repository.FacultyRepository;
import com.academic.erp.security.ApplicationUserPrincipal;
import com.academic.erp.security.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final FacultyRepository facultyRepository;
    private final TokenService tokenService;
    private final OAuthLoginCodeService oauthCodeService;

    public AuthService(
        AuthenticationManager authenticationManager,
        FacultyRepository facultyRepository,
        TokenService tokenService,
        OAuthLoginCodeService oauthCodeService
    ) {
        this.authenticationManager = authenticationManager;
        this.facultyRepository = facultyRepository;
        this.tokenService = tokenService;
        this.oauthCodeService = oauthCodeService;
    }

    /** Local password login is retained as a development-only fallback for testing the gradebook. */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String employeeId = request.employeeId().trim();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(employeeId, request.password())
        );
        FacultyEntity faculty = facultyRepository.findByEmployeeIdIgnoreCase(employeeId)
            .filter(FacultyEntity::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid employee ID or password"));
        TokenService.TokenSession session = tokenService.create(
            faculty.getEmployeeId(), "NORMAL_USER", faculty.getEmail(), faculty.getFullName()
        );
        return new LoginResponse(session.token(), "Bearer", session.expiresAt(), toSummary(faculty));
    }

    @Transactional(readOnly = true)
    public LoginResponse exchangeOAuthCode(String code) {
        OAuthLoginCodeService.LoginIdentity identity = oauthCodeService.consume(code)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "OAuth code is invalid, expired, or already used"));

        if ("NORMAL_USER".equals(identity.role())) {
            FacultyEntity faculty = facultyRepository.findByEmployeeIdIgnoreCase(identity.principalName())
                .filter(FacultyEntity::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Faculty account is not active"));
            identity = new OAuthLoginCodeService.LoginIdentity(
                faculty.getEmployeeId(), "NORMAL_USER", faculty.getEmail(), faculty.getFullName()
            );
        } else if (!"ADMIN".equals(identity.role())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "OAuth role is not authorized");
        }

        TokenService.TokenSession session = tokenService.create(
            identity.principalName(), identity.role(), identity.email(), identity.displayName()
        );
        FacultySummaryResponse summary = new FacultySummaryResponse(
            "NORMAL_USER".equals(identity.role()) ? facultyRepository.findByEmployeeIdIgnoreCase(identity.principalName()).orElseThrow().getId() : null,
            "NORMAL_USER".equals(identity.role()) ? identity.principalName() : null,
            identity.displayName(),
            identity.email(),
            identity.role()
        );
        return new LoginResponse(session.token(), "Bearer", session.expiresAt(), summary);
    }

    @Transactional(readOnly = true)
    public FacultySummaryResponse getSummary(ApplicationUserPrincipal principal) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        if ("ADMIN".equals(principal.role())) {
            return new FacultySummaryResponse(null, null, principal.fullName(), principal.email(), "ADMIN");
        }
        if (!"NORMAL_USER".equals(principal.role())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unsupported application role");
        }
        return facultyRepository.findByEmployeeIdIgnoreCase(principal.username())
            .filter(FacultyEntity::isActive)
            .map(this::toSummary)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Faculty account no longer exists or is inactive"));
    }

    private FacultySummaryResponse toSummary(FacultyEntity faculty) {
        return new FacultySummaryResponse(
            faculty.getId(), faculty.getEmployeeId(), faculty.getFullName(), faculty.getEmail(), "NORMAL_USER"
        );
    }
}
