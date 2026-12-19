package com.example.survey.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "survey_questions")
public class SurveyQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "survey_id", nullable = false)
    private Survey survey;

    @Column(nullable = false, length = 500)
    private String text;

    @Column(nullable = false)
    private boolean required;

    @Column(name = "allowed_options_json", length = 2000)
    private String allowedOptionsJson;

    public Long getId() { return id; }
    public Survey getSurvey() { return survey; }
    public void setSurvey(Survey survey) { this.survey = survey; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }
    public String getAllowedOptionsJson() { return allowedOptionsJson; }
    public void setAllowedOptionsJson(String allowedOptionsJson) { this.allowedOptionsJson = allowedOptionsJson; }
}
