package com.academic.erp.dto;

import java.time.Instant;

public record LoginResponse(
    String accessToken,
    String tokenType,
    Instant expiresAt,
    FacultySummaryResponse account
) { }
