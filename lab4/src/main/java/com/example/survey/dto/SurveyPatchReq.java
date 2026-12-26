package com.example.survey.dto;

import com.example.survey.domain.SurveyStatus;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record SurveyPatchReq(
    @Size(max = 200) String title,
    Instant startsAt,
    Instant endsAt,
    SurveyStatus status
) {}
