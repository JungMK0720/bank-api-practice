package com.bank.core.api;

public record ErrorResponse(
        String code,
        String message
) {
}
