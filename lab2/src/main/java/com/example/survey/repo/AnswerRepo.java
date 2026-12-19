package com.example.survey.repo;

import com.example.survey.domain.SurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnswerRepo extends JpaRepository<SurveyAnswer, Long> {
    List<SurveyAnswer> findAllByParticipationId(Long participationId);
    List<SurveyAnswer> findAllByQuestionId(Long questionId);
}
