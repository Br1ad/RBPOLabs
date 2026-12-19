package com.example.survey.dto;

import com.example.survey.domain.SurveyAnswer;

public record AnswerRes(Long id, Long participationId, Long questionId, String selectedValue) {
    public static AnswerRes from(SurveyAnswer a) {
        return new AnswerRes(a.getId(), a.getParticipation().getId(), a.getQuestion().getId(), a.getSelectedValue());
    }
}
