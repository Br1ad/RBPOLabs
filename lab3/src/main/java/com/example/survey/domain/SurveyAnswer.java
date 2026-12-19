package com.example.survey.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "survey_answers",
    uniqueConstraints = @UniqueConstraint(columnNames = {"participation_id", "question_id"})
)
public class SurveyAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participation_id", nullable = false)
    private SurveyParticipation participation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private SurveyQuestion question;

    @Column(name = "selected_value", nullable = false, length = 500)
    private String selectedValue;

    public Long getId() { return id; }
    public SurveyParticipation getParticipation() { return participation; }
    public void setParticipation(SurveyParticipation participation) { this.participation = participation; }
    public SurveyQuestion getQuestion() { return question; }
    public void setQuestion(SurveyQuestion question) { this.question = question; }
    public String getSelectedValue() { return selectedValue; }
    public void setSelectedValue(String selectedValue) { this.selectedValue = selectedValue; }
}
