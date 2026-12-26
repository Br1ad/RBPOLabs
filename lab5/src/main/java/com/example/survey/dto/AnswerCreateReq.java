package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnswerCreateReq(
    @NotNull Long participationId,
    @NotNull Long questionId,
    @NotBlank @Size(max = 500) String selectedValue
) {}
