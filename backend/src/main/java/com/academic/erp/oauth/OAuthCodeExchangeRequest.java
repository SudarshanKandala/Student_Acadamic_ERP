package com.academic.erp.oauth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OAuthCodeExchangeRequest(
    @NotBlank(message = "OAuth code is required")
    @Size(max = 256, message = "OAuth code is too long")
    String code
) { }
