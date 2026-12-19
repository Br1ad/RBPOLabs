package com.example.survey.repo;

import com.example.survey.domain.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SurveyRepo extends JpaRepository<Survey, Long> {
    List<Survey> findAllByAuthor_Id(Long authorId);
}
