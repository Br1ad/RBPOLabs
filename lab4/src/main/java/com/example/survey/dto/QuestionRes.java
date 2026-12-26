package com.example.survey.dto;

import com.example.survey.domain.SurveyQuestion;

public record QuestionRes(Long id, Long surveyId, String text, boolean required, String allowedOptionsJson) {
    public static QuestionRes from(SurveyQuestion q) {
        return new QuestionRes(q.getId(), q.getSurvey().getId(), q.getText(), q.isRequired(), q.getAllowedOptionsJson());
    }
}
