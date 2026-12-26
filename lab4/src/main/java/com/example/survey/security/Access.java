package com.example.survey.security;

import com.example.survey.domain.*;
import com.example.survey.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Контекстные правила: кто кому кем приходится
@Component("access")
@Transactional(readOnly = true)
public class Access {
    private final SurveyRepo surveys;
    private final QuestionRepo questions;
    private final ParticipationRepo participations;
    private final AnswerRepo answers;

    public Access(SurveyRepo surveys, QuestionRepo questions,
                  ParticipationRepo participations, AnswerRepo answers) {
        this.surveys = surveys;
        this.questions = questions;
        this.participations = participations;
        this.answers = answers;
    }

    private Authentication auth() { return SecurityContextHolder.getContext().getAuthentication(); }

    public Long myId() { return ((AppPrincipal) auth().getPrincipal()).getId(); }

    public boolean admin() {
        return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean owns(Survey s) { return s.getAuthor().getId().equals(myId()); }

    private boolean responds(SurveyParticipation p) { return p.getRespondent().getId().equals(myId()); }

    public boolean canSee(Survey s) { return admin() || s.getStatus() != SurveyStatus.DRAFT || owns(s); }

    public boolean canSee(SurveyParticipation p) { return admin() || responds(p) || owns(p.getSurvey()); }

    public boolean seeSurvey(Long id) {
        return admin() || surveys.findById(id).map(this::canSee).orElse(false);
    }

    public boolean manageSurvey(Long id) {
        return admin() || surveys.findById(id).map(this::owns).orElse(false);
    }

    public boolean seeQuestion(Long id) {
        return admin() || questions.findById(id).map(q -> canSee(q.getSurvey())).orElse(false);
    }

    public boolean manageQuestion(Long id) {
        return admin() || questions.findById(id).map(q -> owns(q.getSurvey())).orElse(false);
    }

    public boolean seeParticipation(Long id) {
        return admin() || participations.findById(id).map(this::canSee).orElse(false);
    }

    public boolean respondent(Long participationId) {
        return participations.findById(participationId).map(this::responds).orElse(false);
    }

    public boolean authorOfParticipation(Long participationId) {
        return admin() || participations.findById(participationId).map(p -> owns(p.getSurvey())).orElse(false);
    }

    public boolean seeAnswer(Long id) {
        return admin() || answers.findById(id).map(a -> canSee(a.getParticipation())).orElse(false);
    }

    public boolean ownAnswer(Long id) {
        return answers.findById(id).map(a -> responds(a.getParticipation())).orElse(false);
    }
}
