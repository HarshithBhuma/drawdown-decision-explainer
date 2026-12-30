package com.harshithbhuma.drawdown.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DrawdownRequest(
        @NotBlank String facilityId,
        @NotBlank String borrowerStatus,
        @NotNull BigDecimal facilityLimit,
        @NotNull BigDecimal currentUtilized,
        @NotNull BigDecimal requestedAmount) {}
