package com.example.survey.dto;

import com.example.survey.domain.SurveyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record SurveyCreateReq(
    @NotBlank @Size(max = 200) String title,
    @NotNull Long authorId,
    Instant startsAt,
    Instant endsAt,
    SurveyStatus status
) {}
