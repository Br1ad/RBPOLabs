package com.example.survey.repo;

import com.example.survey.domain.SurveyParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParticipationRepo extends JpaRepository<SurveyParticipation, Long> {
    List<SurveyParticipation> findAllBySurveyId(Long surveyId);
    List<SurveyParticipation> findAllByRespondentId(Long respondentId);
}
