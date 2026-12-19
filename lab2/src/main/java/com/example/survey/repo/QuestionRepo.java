package com.example.survey.repo;

import com.example.survey.domain.SurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepo extends JpaRepository<SurveyQuestion, Long> {
    List<SurveyQuestion> findAllBySurveyId(Long surveyId);
}
