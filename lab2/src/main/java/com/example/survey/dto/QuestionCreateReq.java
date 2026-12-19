package com.example.survey.dto;

import jakarta.validation.constraints.*;

public record QuestionCreateReq(@NotNull Long surveyId, @NotBlank @Size(max = 1000) String text, boolean required, @NotBlank String allowedOptionsJson) {}
