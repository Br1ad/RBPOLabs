package com.example.survey.dto;

import com.example.survey.domain.ParticipationStatus;
import com.example.survey.domain.SurveyParticipation;
import java.time.Instant;

public record ParticipationRes(
    Long id,
    Long surveyId,
    Long respondentId,
    ParticipationStatus status,
    Instant submittedAt
) {
    public static ParticipationRes from(SurveyParticipation p) {
        return new ParticipationRes(
            p.getId(),
            p.getSurvey().getId(),
            p.getRespondent().getId(),
            p.getStatus(),
            p.getSubmittedAt()
        );
    }
}
