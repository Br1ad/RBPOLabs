package com.example.survey.service;

import com.example.survey.domain.*;
import com.example.survey.dto.*;
import com.example.survey.repo.*;
import com.example.survey.security.Access;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class SurveyServices {
    private final UserRepo userRepo;
    private final SurveyRepo surveyRepo;
    private final QuestionRepo questionRepo;
    private final ParticipationRepo participationRepo;
    private final AnswerRepo answerRepo;
    private final Access access;
    private final PasswordEncoder encoder;

    public SurveyServices(UserRepo userRepo, SurveyRepo surveyRepo, QuestionRepo questionRepo,
                          ParticipationRepo participationRepo, AnswerRepo answerRepo,
                          Access access, PasswordEncoder encoder) {
        this.access = access;
        this.encoder = encoder;
        this.userRepo = userRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.participationRepo = participationRepo;
        this.answerRepo = answerRepo;
    }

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

    private void requireDraft(Survey s) {
        if (s.getStatus() != SurveyStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT survey can be changed");
        }
    }

    private void requireEditable(SurveyParticipation p) {
        if (p.getStatus() != ParticipationStatus.IN_PROGRESS || p.getSurvey().getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Answers can be changed only before submit in ACTIVE survey");
        }
    }

    // --- Users CRUD ---
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserRes> listUsers() {
        return userRepo.findAll().stream().map(UserRes::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public UserRes getUser(Long id) {
        return UserRes.from(findUser(id));
    }

    @Transactional
    public UserRes register(UserCreateReq req) {
        return newUser(req);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserRes createUser(UserCreateReq req) {
        return newUser(req);
    }

    private UserRes newUser(UserCreateReq req) {
        if (userRepo.existsByUsernameIgnoreCase(req.username())) {
            throw new IllegalStateException("Username is already taken");
        }
        if (req.password().toLowerCase().contains(req.username().toLowerCase())) {
            throw new IllegalArgumentException("Password must not contain username");
        }
        User u = new User();
        u.setUsername(req.username());
        u.setFullName(req.fullName().trim());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRole(Role.USER);
        return UserRes.from(userRepo.save(u));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UserRes changeStatus(Long id, UserStatusReq req) {
        if (id.equals(access.myId())) {
            throw new IllegalStateException("Administrator cannot change own status or role");
        }
        User u = findUser(id);
        if (req.role() != null) u.setRole(req.role());
        if (req.enabled() != null) {
            u.setEnabled(req.enabled());
            if (req.enabled()) {
                u.setLockedUntil(null);
                u.setFailedAttempts(0);
            }
        }
        return UserRes.from(userRepo.save(u));
    }

    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @Transactional
    public UserRes patchUser(Long id, UserPatchReq req) {
        User u = findUser(id);
        if (req.username() != null && !req.username().isBlank()
                && !req.username().equalsIgnoreCase(u.getUsername())) {
            if (userRepo.existsByUsernameIgnoreCase(req.username())) {
                throw new IllegalStateException("Username is already taken");
            }
            u.setUsername(req.username());
        }
        if (req.fullName() != null && !req.fullName().isBlank()) u.setFullName(req.fullName().trim());
        return UserRes.from(userRepo.save(u));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteUser(Long id) {
        if (id.equals(access.myId())) {
            throw new IllegalStateException("Administrator cannot delete own account");
        }
        User u = findUser(id);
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
        return surveyRepo.findAll().stream().filter(access::canSee).map(SurveyRes::from).toList();
    }

    @PreAuthorize("@access.seeSurvey(#id)")
    public SurveyRes getSurvey(Long id) {
        return SurveyRes.from(findSurvey(id));
    }

    @PreAuthorize("hasRole('ADMIN') or #req.authorId() == principal.id")
    @Transactional
    public SurveyRes createSurvey(SurveyCreateReq req) {
        validateDates(req.startsAt(), req.endsAt());
        Survey s = new Survey();
        s.setTitle(req.title().trim());
        s.setAuthor(findUser(req.authorId()));
        s.setStartsAt(req.startsAt());
        s.setEndsAt(req.endsAt());
        if (req.status() != null && req.status() != SurveyStatus.DRAFT) {
            throw new IllegalStateException("New survey is always DRAFT, use publish");
        }
        s.setStatus(SurveyStatus.DRAFT);
        return SurveyRes.from(surveyRepo.save(s));
    }

    @PreAuthorize("@access.manageSurvey(#id)")
    @Transactional
    public SurveyRes patchSurvey(Long id, SurveyPatchReq req) {
        Survey s = findSurvey(id);
        requireDraft(s);
        if (req.status() != null) {
            throw new IllegalStateException("Status is changed only by publish and close");
        }
        if (req.title() != null && !req.title().isBlank()) s.setTitle(req.title().trim());
        if (req.startsAt() != null) s.setStartsAt(req.startsAt());
        if (req.endsAt() != null) s.setEndsAt(req.endsAt());
        validateDates(s.getStartsAt(), s.getEndsAt());
        return SurveyRes.from(surveyRepo.save(s));
    }

    @PreAuthorize("@access.manageSurvey(#id)")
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
        return questionRepo.findAll().stream().filter(q -> access.canSee(q.getSurvey())).map(QuestionRes::from).toList();
    }

    @PreAuthorize("@access.seeQuestion(#id)")
    public QuestionRes getQuestion(Long id) {
        return QuestionRes.from(findQuestion(id));
    }

    @PreAuthorize("@access.manageSurvey(#req.surveyId())")
    @Transactional
    public QuestionRes createQuestion(QuestionCreateReq req) {
        SurveyQuestion q = new SurveyQuestion();
        Survey survey = findSurvey(req.surveyId());
        requireDraft(survey);
        q.setSurvey(survey);
        q.setText(req.text().trim());
        q.setRequired(req.required());
        q.setAllowedOptionsJson(req.allowedOptionsJson());
        return QuestionRes.from(questionRepo.save(q));
    }

    @PreAuthorize("@access.manageQuestion(#id)")
    @Transactional
    public QuestionRes patchQuestion(Long id, QuestionPatchReq req) {
        SurveyQuestion q = findQuestion(id);
        requireDraft(q.getSurvey());
        if (req.text() != null && !req.text().isBlank()) q.setText(req.text().trim());
        if (req.required() != null) q.setRequired(req.required());
        if (req.allowedOptionsJson() != null) q.setAllowedOptionsJson(req.allowedOptionsJson());
        return QuestionRes.from(questionRepo.save(q));
    }

    @PreAuthorize("@access.manageQuestion(#id)")
    @Transactional
    public void deleteQuestion(Long id) {
        SurveyQuestion q = findQuestion(id);
        requireDraft(q.getSurvey());
        answerRepo.deleteAllByQuestion_Id(id);
        questionRepo.delete(q);
    }

    // --- Participations CRUD ---
    public List<ParticipationRes> listParticipations() {
        return participationRepo.findAll().stream().filter(access::canSee).map(ParticipationRes::from).toList();
    }

    @PreAuthorize("@access.seeParticipation(#id)")
    public ParticipationRes getParticipation(Long id) {
        return ParticipationRes.from(findParticipation(id));
    }

    @PreAuthorize("hasRole('ADMIN') or #req.respondentId() == principal.id")
    @Transactional
    public ParticipationRes createParticipation(ParticipationCreateReq req) {
        SurveyParticipation p = new SurveyParticipation();
        Survey survey = findSurvey(req.surveyId());
        if (survey.getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Participation is possible only in ACTIVE survey");
        }
        if (req.status() != null && req.status() != ParticipationStatus.IN_PROGRESS) {
            throw new IllegalStateException("New participation is always IN_PROGRESS, use submit");
        }
        p.setSurvey(survey);
        p.setRespondent(findUser(req.respondentId()));
        p.setStatus(ParticipationStatus.IN_PROGRESS);
        return ParticipationRes.from(participationRepo.save(p));
    }

    // PATCH не должен обходить проверки submit и reopen
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ParticipationRes patchParticipation(Long id, ParticipationPatchReq req) {
        if (req.status() == null) return ParticipationRes.from(findParticipation(id));
        return req.status() == ParticipationStatus.SUBMITTED ? submitParticipation(id) : reopenParticipation(id);
    }

    @PreAuthorize("hasRole('ADMIN') or @access.respondent(#id)")
    @Transactional
    public void deleteParticipation(Long id) {
        SurveyParticipation p = findParticipation(id);
        if (!access.admin() && p.getStatus() != ParticipationStatus.IN_PROGRESS) {
            throw new IllegalStateException("Submitted participation cannot be deleted");
        }
        answerRepo.deleteAllByParticipation_Id(id);
        participationRepo.delete(p);
    }

    // --- Answers CRUD ---
    public List<AnswerRes> listAnswers() {
        return answerRepo.findAll().stream().filter(a -> access.canSee(a.getParticipation())).map(AnswerRes::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public List<AnswerRes> listAnswersByUser(Long userId) {
        findUser(userId);
        return answerRepo.findAllByParticipation_Respondent_Id(userId).stream()
            .map(AnswerRes::from)
            .toList();
    }

    @PreAuthorize("@access.seeAnswer(#id)")
    public AnswerRes getAnswer(Long id) {
        return AnswerRes.from(findAnswer(id));
    }

    @PreAuthorize("@access.respondent(#req.participationId())")
    @Transactional
    public AnswerRes createAnswer(AnswerCreateReq req) {
        SurveyParticipation p = findParticipation(req.participationId());
        requireEditable(p);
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

    @PreAuthorize("@access.ownAnswer(#id)")
    @Transactional
    public AnswerRes patchAnswer(Long id, AnswerPatchReq req) {
        SurveyAnswer a = findAnswer(id);
        requireEditable(a.getParticipation());
        if (req.selectedValue() != null && !req.selectedValue().isBlank()) {
            a.setSelectedValue(req.selectedValue().trim());
        }
        return AnswerRes.from(answerRepo.save(a));
    }

    @PreAuthorize("@access.ownAnswer(#id)")
    @Transactional
    public void deleteAnswer(Long id) {
        SurveyAnswer a = findAnswer(id);
        requireEditable(a.getParticipation());
        answerRepo.delete(a);
    }

    // --- 5 Бизнес-операций ---
    @PreAuthorize("@access.manageSurvey(#surveyId)")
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

    @PreAuthorize("@access.manageSurvey(#surveyId)")
    @Transactional
    public SurveyRes closeSurvey(Long surveyId) {
        Survey s = findSurvey(surveyId);
        if (s.getStatus() != SurveyStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE survey can be closed");
        }
        s.setStatus(SurveyStatus.CLOSED);
        return SurveyRes.from(surveyRepo.save(s));
    }

    @PreAuthorize("@access.manageSurvey(#surveyId)")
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

    @PreAuthorize("hasRole('ADMIN') or @access.respondent(#participationId)")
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

    @PreAuthorize("@access.authorOfParticipation(#participationId)")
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
