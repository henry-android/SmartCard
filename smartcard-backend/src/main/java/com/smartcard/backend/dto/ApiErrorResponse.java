package com.smartcard.backend.dto;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        String errorCode,
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp) {
}
