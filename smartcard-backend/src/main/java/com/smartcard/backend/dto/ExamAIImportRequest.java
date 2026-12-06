package com.smartcard.backend.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ExamAIImportRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        @NotNull @Positive Integer duration,
        Boolean isPublic,
        @NotEmpty List<@Valid AIExamQuestionDTO> questions) {
}
