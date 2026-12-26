package com.example.survey.security;

import com.example.survey.domain.*;
import com.example.survey.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("accessGuard")
public class AccessGuard {
    private final UserRepo userRepo;
    private final SurveyRepo surveyRepo;
    private final QuestionRepo questionRepo;
    private final ParticipationRepo participationRepo;
    private final AnswerRepo answerRepo;

    public AccessGuard(UserRepo userRepo, SurveyRepo surveyRepo, QuestionRepo questionRepo,
                       ParticipationRepo participationRepo, AnswerRepo answerRepo) {
        this.userRepo = userRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.participationRepo = participationRepo;
        this.answerRepo = answerRepo;
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public Optional<User> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        return userRepo.findByUsername(auth.getName());
    }

    public boolean canManageSurvey(Long surveyId) {
        if (isAdmin()) return true;
        Optional<User> me = currentUser();
        if (me.isEmpty()) return false;
        return surveyRepo.findById(surveyId)
            .map(s -> s.getAuthor().getId().equals(me.get().getId()))
            .orElse(true); // let service return 404
    }

    public boolean canManageQuestion(Long questionId) {
        if (isAdmin()) return true;
        Optional<User> me = currentUser();
        if (me.isEmpty()) return false;
        return questionRepo.findById(questionId)
            .map(q -> q.getSurvey().getAuthor().getId().equals(me.get().getId()))
            .orElse(true);
    }

    public boolean canAccessParticipation(Long participationId) {
        if (isAdmin()) return true;
        Optional<User> me = currentUser();
        if (me.isEmpty()) return false;
        return participationRepo.findById(participationId)
            .map(p -> p.getRespondent().getId().equals(me.get().getId()))
            .orElse(true);
    }

    public boolean canAccessAnswer(Long answerId) {
        if (isAdmin()) return true;
        Optional<User> me = currentUser();
        if (me.isEmpty()) return false;
        return answerRepo.findById(answerId)
            .map(a -> a.getParticipation().getRespondent().getId().equals(me.get().getId()))
            .orElse(true);
    }
}
