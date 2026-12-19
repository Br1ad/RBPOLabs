package com.example.survey.dto;

import com.example.survey.domain.ParticipationStatus;
import jakarta.validation.constraints.NotNull;

public record ParticipationCreateReq(
    @NotNull Long surveyId,
    @NotNull Long respondentId,
    ParticipationStatus status
) {}
