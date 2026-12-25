package com.bankdigital.bankdigital_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record LimiteRequest(
        @NotNull @PositiveOrZero BigDecimal novoLimite
) {}
