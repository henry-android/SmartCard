package com.smartcard.backend.dto;

import jakarta.validation.constraints.NotNull;

public record ExamVisibilityUpdateRequest(@NotNull Boolean isPublic) {
}
