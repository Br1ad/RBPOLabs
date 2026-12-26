package com.example.survey.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "survey_participations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"survey_id", "respondent_id"})
)
public class SurveyParticipation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "survey_id", nullable = false)
    private Survey survey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "respondent_id", nullable = false)
    private User respondent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ParticipationStatus status = ParticipationStatus.IN_PROGRESS;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    public Long getId() { return id; }
    public Survey getSurvey() { return survey; }
    public void setSurvey(Survey survey) { this.survey = survey; }
    public User getRespondent() { return respondent; }
    public void setRespondent(User respondent) { this.respondent = respondent; }
    public ParticipationStatus getStatus() { return status; }
    public void setStatus(ParticipationStatus status) { this.status = status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
}
