package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record AnswerPatchReq(
    @Size(max = 500) String selectedValue
) {}
