package com.bankdigital.bankdigital_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PixRequest(
        @NotBlank String numeroContaOrigem,
        @NotBlank String numeroContaDestino,
        @NotNull @Positive BigDecimal valor
) {}
