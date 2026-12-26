package com.example.survey.service;

import com.example.survey.domain.*;
import com.example.survey.dto.*;
import com.example.survey.repo.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SurveyServices {
    private final UserRepo userRepo;
    private final SurveyRepo surveyRepo;
    private final QuestionRepo questionRepo;
    private final ParticipationRepo participationRepo;
    private final AnswerRepo answerRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionRepo sessionRepo;

    public SurveyServices(UserRepo userRepo, SurveyRepo surveyRepo, QuestionRepo questionRepo,
                          ParticipationRepo participationRepo, AnswerRepo answerRepo,
                          PasswordEncoder passwordEncoder, UserSessionRepo sessionRepo) {
        this.sessionRepo = sessionRepo;
        this.userRepo = userRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.participationRepo = participationRepo;
        this.answerRepo = answerRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // --- Helpers ---
    private User findUser(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new NoSuchElementException("User not found: " + id));
    }

    private Survey findSurvey(Long id) {
        return surveyRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Survey not found: " + id));
    }

    private SurveyQuestion findQuestion(Long id) {
        return questionRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Question not found: " + id));
    }

    private SurveyParticipation findParticipation(Long id) {
        return participationRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Participation not found: " + id));
    }

    private SurveyAnswer findAnswer(Long id) {
        return answerRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Answer not found: " + id));
    }

    private void validateDates(Instant startsAt, Instant endsAt) {
        if (startsAt != null && endsAt != null && !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        if (!(hasUpper && hasLower && hasDigit && hasSpecial)) {
            throw new IllegalArgumentException("Password must contain uppercase, lowercase, digit and special character");
        }
    }

    // --- Auth / Registration ---
    @Transactional
    public UserRes registerUser(RegisterReq req) {
        String username = req.username().trim();
        if (userRepo.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists");
        }
        validatePasswordStrength(req.password());

        User u = new User();
        u.setUsername(username);
        u.setFullName(req.fullName().trim());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(Role.RESPONDENT); // self-registration cannot escalate privileges
        u.setEnabled(true);
        u.setLocked(false);
        return UserRes.from(userRepo.save(u));
    }

    // --- Users CRUD ---
    public List<UserRes> listUsers() {
        return userRepo.findAll().stream().map(UserRes::from).toList();
    }

    public UserRes getUser(Long id) {
        return UserRes.from(findUser(id));
    }

    @Transactional
    public UserRes createUser(UserCreateReq req) {
        String username = req.username().trim();
        if (userRepo.existsByUsername(username)) {
            throw new IllegalStateException("Username already exists");
        }
        validatePasswordStrength(req.password());

        User u = new User();
        u.setUsername(username);
        u.setFullName(req.fullName().trim());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(req.role() != null ? req.role() : Role.RESPONDENT);
        u.setEnabled(req.enabled() == null || req.enabled());
        u.setLocked(req.locked() != null && req.locked());
        return UserRes.from(userRepo.save(u));
    }

    @Transactional
    public UserRes patchUser(Long id, UserPatchReq req) {
        User u = findUser(id);
        if (req.username() != null && !req.username().isBlank()
                && !req.username().trim().equals(u.getUsername())) {
            sessionRepo.revokeAll(u.getUsername()); // старые токены не должны достаться новому логину
            u.setUsername(req.username().trim());
        }
        if (req.fullName() != null && !req.fullName().isBlank()) u.setFullName(req.fullName().trim());
        if (req.password() != null && !req.password().isBlank()) {
            validatePasswordStrength(req.password());
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        if (req.role() != null) u.setRole(req.role());
        if (req.enabled() != null) u.setEnabled(req.enabled());
        if (req.locked() != null) u.setLocked(req.locked());
        return UserRes.from(userRepo.save(u));
    }

    @Transactional
    public void deleteUser(Long id) {
        User u = findUser(id);
        sessionRepo.revokeAll(u.getUsername());
        for (SurveyParticipation p : participationRepo.findAllByRespondent_Id(u.getId())) {
            answerRepo.deleteAllByParticipation_Id(p.getId());
            participationRepo.delete(p);
        }
        for (Survey s : surveyRepo.findAllByAuthor_Id(u.getId())) {
            deleteSurvey(s.getId());
        }
        userRepo.delete(u);
    }

    // --- Surveys CRUD ---
    public List<SurveyRes> listSurveys() {
        return surveyRepo.findAll().stream().map(SurveyRes::from).toList();
    }

    public SurveyRes getSurvey(Long id) {
        return SurveyRes.from(findSurvey(id));
    }

    @Transactional
    public SurveyRes createSurvey(SurveyCreateReq req) {
        validateDates(req.startsAt(), req.endsAt());
        Survey s = new Survey();
        s.setTitle(req.title().trim());
        s.setAuthor(findUser(req.authorId()));
        s.setStartsAt(req.startsAt());
        s.setEndsAt(req.endsAt());
        s.setStatus(req.status() != null ? req.status() : SurveyStatus.DRAFT);
        return SurveyRes.from(surveyRepo.save(s));
    }

    @Transactional
    public SurveyRes patchSurvey(Long id, SurveyPatchReq req) {
        Survey s = findSurvey(id);
        if (req.title() != null && !req.title().isBlank()) s.setTitle(req.title().trim());
        if (req.startsAt() != null) s.setStartsAt(req.startsAt());
        if (req.endsAt() != null) s.setEndsAt(req.endsAt());
        validateDates(s.getStartsAt(), s.getEndsAt());
        if (req.status() != null) s.setStatus(req.status());
        return SurveyRes.from(surveyRepo.save(s));
    }

    @Transactional
    public void deleteSurvey(Long id) {
        Survey s = findSurvey(id);
        for (SurveyParticipation p : participationRepo.findAllBySurvey_Id(id)) {
            answerRepo.deleteAllByParticipation_Id(p.getId());
        }
        participationRepo.deleteAllBySurvey_Id(id);
        for (SurveyQuestion q : questionRepo.findAllBySurvey_Id(id)) {
            answerRepo.deleteAllByQuestion_Id(q.getId());
        }
        questionRepo.deleteAllBySurvey_Id(id);
        surveyRepo.delete(s);
    }

    // --- Questions CRUD ---
    public List<QuestionRes> listQuestions() {
        return questionRepo.findAll().stream().map(QuestionRes::from).toList();
    }

    public QuestionRes getQuestion(Long id) {
        return QuestionRes.from(findQuestion(id));
    }

    @Transactional
    public QuestionRes createQuestion(QuestionCreateReq req) {
        SurveyQuestion q = new SurveyQuestion();
        q.setSurvey(findSurvey(req.surveyId()));
        q.setText(req.text().trim());
        q.setRequired(req.required());
        q.setAllowedOptionsJson(req.allowedOptionsJson());
        return QuestionRes.from(questionRepo.save(q));
    }

    @Transactional
    public QuestionRes patchQuestion(Long id, QuestionPatchReq req) {
        SurveyQuestion q = findQuestion(id);
        if (req.text() != null && !req.text().isBlank()) q.setText(req.text().trim());
        if (req.required() != null) q.setRequired(req.required());
        if (req.allowedOptionsJson() != null) q.setAllowedOptionsJson(req.allowedOptionsJson());
        return QuestionRes.from(questionRepo.save(q));
    }

    @Transactional
    public void deleteQuestion(Long id) {
        SurveyQuestion q = findQuestion(id);
        answerRepo.deleteAllByQuestion_Id(id);
        questionRepo.delete(q);
    }

    // --- Participations CRUD ---
    public List<ParticipationRes> listParticipations() {
        return participationRepo.findAll().stream().map(ParticipationRes::from).toList();
    }

    public ParticipationRes getParticipation(Long id) {
        return ParticipationRes.from(findParticipation(id));
    }

    @Transactional
    public ParticipationRes createParticipation(ParticipationCreateReq req) {
        SurveyParticipation p = new SurveyParticipation();
        p.setSurvey(findSurvey(req.surveyId()));
        p.setRespondent(findUser(req.respondentId()));
        ParticipationStatus st = req.status() != null ? req.status() : ParticipationStatus.IN_PROGRESS;
        p.setStatus(st);
        if (st == ParticipationStatus.SUBMITTED) {
            p.setSubmittedAt(Instant.now());
        }
        return ParticipationRes.from(participationRepo.save(p));
    }

    @Transactional
    public ParticipationRes patchParticipation(Long id, ParticipationPatchReq req) {
        SurveyParticipation p = findParticipation(id);
        if (req.status() != null) {
            p.setStatus(req.status());
            if (req.status() == ParticipationStatus.SUBMITTED) {
                p.setSubmittedAt(Instant.now());
            } else {
                p.setSubmittedAt(null);
            }
        }
        return ParticipationRes.from(participationRepo.save(p));
    }

    @Transactional
    public void deleteParticipation(Long id) {
        SurveyParticipation p = findParticipation(id);
        answerRepo.deleteAllByParticipation_Id(id);
        participationRepo.delete(p);
    }

    // --- Answers CRUD ---
    public List<AnswerRes> listAnswers() {
        return answerRepo.findAll().stream().map(AnswerRes::from).toList();
    }

    public List<AnswerRes> listAnswersByUser(Long userId) {
        findUser(userId);
        return answerRepo.findAllByParticipation_Respondent_Id(userId).stream()
            .map(AnswerRes::from)
            .toList();
    }

    public AnswerRes getAnswer(Long id) {
        return AnswerRes.from(findAnswer(id));
    }

    @Transactional
    public AnswerRes createAnswer(AnswerCreateReq req) {
        SurveyParticipation p = findParticipation(req.participationId());
        SurveyQuestion q = findQuestion(req.questionId());
        if (!p.getSurvey().getId().equals(q.getSurvey().getId())) {
            throw new IllegalArgumentException("Question does not belong to the participation's survey");
        }
        SurveyAnswer a = new SurveyAnswer();
        a.setParticipation(p);
        a.setQuestion(q);
        a.setSelectedValue(req.selectedValue().trim());
        return AnswerRes.from(answerRepo.save(a));
    }

    @Transactional
    public AnswerRes patchAnswer(Long id, AnswerPatchReq req) {
        SurveyAnswer a = findAnswer(id);
        if (req.selectedValue() != null && !req.selectedValue().isBlank()) {
            a.setSelectedValue(req.selectedValue().trim());
        }
        return AnswerRes.from(answerRepo.save(a));
    }

    @Transactional
    public void deleteAnswer(Long id) {
        answerRepo.delete(findAnswer(id));
    }

    // =========================================================================
    // 5 БИЗНЕС-ОПЕРАЦИЙ (Задание 3 + авторизация Задания 4)
    // =========================================================================

    @Transactional
    public SurveyRes publishSurvey(Long surveyId) {
        Survey s = findSurvey(surveyId);
        if (s.getStatus() != SurveyStatus.DRAFT) {
            throw new IllegalStateException("Publish is allowed only from DRAFT status");
        }
        if (questionRepo.countBySurvey_Id(surveyId) == 0) {
            throw new IllegalStateException("Cannot publish survey without questions");
        }
        validateDates(s.getStartsAt(), s.getEndsAt());
        s.setStatus(SurveyStatus.ACTIVE);
        return SurveyRes.from(surveyRepo.save(s));
    }

    @Transactional
    public SurveyRes closeSurvey(Long surveyId) {
        Survey s = findSurvey(surveyId);
        if (s.getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE survey can be closed");
        }
        s.setStatus(SurveyStatus.CLOSED);
        return SurveyRes.from(surveyRepo.save(s));
    }

    @Transactional
    public SurveyRes cloneSurvey(Long surveyId) {
        Survey original = findSurvey(surveyId);
        Survey copy = new Survey();
        copy.setTitle(original.getTitle() + " (Copy)");
        copy.setAuthor(original.getAuthor());
        copy.setStartsAt(original.getStartsAt());
        copy.setEndsAt(original.getEndsAt());
        copy.setStatus(SurveyStatus.DRAFT);
        Survey savedCopy = surveyRepo.save(copy);

        for (SurveyQuestion q : questionRepo.findAllBySurvey_Id(surveyId)) {
            SurveyQuestion qCopy = new SurveyQuestion();
            qCopy.setSurvey(savedCopy);
            qCopy.setText(q.getText());
            qCopy.setRequired(q.isRequired());
            qCopy.setAllowedOptionsJson(q.getAllowedOptionsJson());
            questionRepo.save(qCopy);
        }
        return SurveyRes.from(savedCopy);
    }

    @Transactional
    public ParticipationRes submitParticipation(Long participationId) {
        SurveyParticipation p = findParticipation(participationId);
        if (p.getStatus() != ParticipationStatus.IN_PROGRESS) {
            throw new IllegalStateException("Participation must be in IN_PROGRESS status");
        }
        if (p.getSurvey().getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Survey must be ACTIVE to submit participation");
        }
        long requiredCount = questionRepo.countBySurvey_IdAndRequiredTrue(p.getSurvey().getId());
        long answeredRequired = answerRepo.countByParticipation_IdAndQuestion_RequiredTrue(participationId);
        if (answeredRequired < requiredCount) {
            throw new IllegalStateException("Not all required questions are answered");
        }
        p.setStatus(ParticipationStatus.SUBMITTED);
        p.setSubmittedAt(Instant.now());
        return ParticipationRes.from(participationRepo.save(p));
    }

    @Transactional
    public ParticipationRes reopenParticipation(Long participationId) {
        SurveyParticipation p = findParticipation(participationId);
        if (p.getStatus() != ParticipationStatus.SUBMITTED) {
            throw new IllegalStateException("Only SUBMITTED participation can be reopened");
        }
        if (p.getSurvey().getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Cannot reopen participation for a non-ACTIVE survey");
        }
        p.setStatus(ParticipationStatus.IN_PROGRESS);
        p.setSubmittedAt(null);
        return ParticipationRes.from(participationRepo.save(p));
    }
}
