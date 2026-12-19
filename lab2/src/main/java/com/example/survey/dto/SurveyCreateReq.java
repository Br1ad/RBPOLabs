package com.example.survey.dto;

import com.example.survey.domain.SurveyStatus;
import jakarta.validation.constraints.*;
import java.time.Instant;

public record SurveyCreateReq(
        @NotBlank @Size(max = 200) String title,
        @NotNull Long authorId,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        SurveyStatus status
) {}
