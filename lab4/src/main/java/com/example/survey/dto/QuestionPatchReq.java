package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record QuestionPatchReq(
    @Size(max = 500) String text,
    Boolean required,
    @Size(max = 2000) String allowedOptionsJson
) {}
