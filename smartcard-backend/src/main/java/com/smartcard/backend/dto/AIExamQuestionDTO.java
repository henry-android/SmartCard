package com.smartcard.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class AIExamQuestionDTO {
    @NotBlank
    @Size(max = 10000)
    private String content;

    @Size(max = 10000)
    private String explanation;

    @NotEmpty
    @Size(max = 5)
    private List<@Valid AIExamOptionDTO> options;

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public String getExplanation() {
        return explanation;
    }
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
    public List<AIExamOptionDTO> getOptions() {
        return options;
    }
    public void setOptions(List<AIExamOptionDTO> options) {
        this.options = options;
    }
}
