package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record QuestionPatchReq(@Size(max = 1000) String text, Boolean required, String allowedOptionsJson) {}
