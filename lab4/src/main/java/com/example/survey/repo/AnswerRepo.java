package com.example.survey.repo;

import com.example.survey.domain.SurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepo extends JpaRepository<SurveyAnswer, Long> {
    List<SurveyAnswer> findAllByParticipation_Respondent_Id(Long respondentId);
    long countByParticipation_IdAndQuestion_RequiredTrue(Long participationId);
    void deleteAllByParticipation_Id(Long participationId);
    void deleteAllByQuestion_Id(Long questionId);
}
