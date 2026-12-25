package com.bankdigital.bankdigital_api.dto;

public record StripeDepositoResponse(
        String sessionId,
        String checkoutUrl,
        String status
) {}
