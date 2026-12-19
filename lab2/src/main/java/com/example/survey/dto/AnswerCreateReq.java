package com.example.survey.dto;

import jakarta.validation.constraints.*;

public record AnswerCreateReq(@NotNull Long participationId, @NotNull Long questionId, @NotBlank @Size(max = 500) String selectedValue) {}
