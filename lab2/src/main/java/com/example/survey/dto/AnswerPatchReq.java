package com.example.survey.dto;

import jakarta.validation.constraints.*;

public record AnswerPatchReq(@NotBlank @Size(max = 500) String selectedValue) {}
