package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuestionCreateReq(
    @NotNull Long surveyId,
    @NotBlank @Size(max = 500) String text,
    boolean required,
    @Size(max = 2000) String allowedOptionsJson
) {}
