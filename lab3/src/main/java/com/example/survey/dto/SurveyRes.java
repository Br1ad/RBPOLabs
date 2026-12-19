package com.example.survey.dto;

import com.example.survey.domain.Survey;
import com.example.survey.domain.SurveyStatus;
import java.time.Instant;

public record SurveyRes(
    Long id,
    String title,
    Long authorId,
    Instant startsAt,
    Instant endsAt,
    SurveyStatus status,
    Instant createdAt,
    Instant updatedAt
) {
    public static SurveyRes from(Survey s) {
        return new SurveyRes(
            s.getId(),
            s.getTitle(),
            s.getAuthor().getId(),
            s.getStartsAt(),
            s.getEndsAt(),
            s.getStatus(),
            s.getCreatedAt(),
            s.getUpdatedAt()
        );
    }
}
