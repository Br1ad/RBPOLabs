package com.example.survey.service;

import com.example.survey.domain.*;
import com.example.survey.dto.*;
import com.example.survey.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class SurveyServices {

    private final UserRepo userRepo;
    private final SurveyRepo surveyRepo;
    private final QuestionRepo questionRepo;
    private final ParticipationRepo participationRepo;
    private final AnswerRepo answerRepo;

    public SurveyServices(UserRepo userRepo, SurveyRepo surveyRepo, QuestionRepo questionRepo,
                          ParticipationRepo participationRepo, AnswerRepo answerRepo) {
        this.userRepo = userRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.participationRepo = participationRepo;
        this.answerRepo = answerRepo;
    }

    // --- Users ---
    public List<UserRes> listUsers() { return userRepo.findAll().stream().map(UserRes::from).toList(); }
    public UserRes getUser(Long id) { return UserRes.from(findUser(id)); }
    public UserRes createUser(UserCreateReq req) {
        User u = new User();
        u.setUsername(req.username().trim());
        u.setFullName(req.fullName().trim());
        return UserRes.from(userRepo.save(u));
    }
    public UserRes patchUser(Long id, UserPatchReq req) {
        User u = findUser(id);
        if (req.username() != null && !req.username().isBlank()) u.setUsername(req.username().trim());
        if (req.fullName() != null && !req.fullName().isBlank()) u.setFullName(req.fullName().trim());
        return UserRes.from(userRepo.save(u));
    }
    public void deleteUser(Long id) {
        findUser(id);
        participationRepo.findAllByRespondentId(id).forEach(p -> deleteParticipation(p.getId()));
        surveyRepo.findAllByAuthorId(id).forEach(s -> deleteSurvey(s.getId()));
        userRepo.deleteById(id);
    }

    // --- Surveys ---
    public List<SurveyRes> listSurveys() { return surveyRepo.findAll().stream().map(SurveyRes::from).toList(); }
    public SurveyRes getSurvey(Long id) { return SurveyRes.from(findSurvey(id)); }
    public SurveyRes createSurvey(SurveyCreateReq req) {
        validateDates(req.startsAt(), req.endsAt());
        User author = findUser(req.authorId());
        Survey s = new Survey();
        s.setTitle(req.title().trim());
        s.setAuthor(author);
        s.setStartsAt(req.startsAt());
        s.setEndsAt(req.endsAt());
        s.setStatus(req.status() != null ? req.status() : SurveyStatus.DRAFT);
        return SurveyRes.from(surveyRepo.save(s));
    }
    public SurveyRes patchSurvey(Long id, SurveyPatchReq req) {
        Survey s = findSurvey(id);
        Instant starts = req.startsAt() != null ? req.startsAt() : s.getStartsAt();
        Instant ends = req.endsAt() != null ? req.endsAt() : s.getEndsAt();
        validateDates(starts, ends);
        if (req.title() != null && !req.title().isBlank()) s.setTitle(req.title().trim());
        s.setStartsAt(starts);
        s.setEndsAt(ends);
        if (req.status() != null) s.setStatus(req.status());
        return SurveyRes.from(surveyRepo.save(s));
    }
    public void deleteSurvey(Long id) {
        findSurvey(id);
        participationRepo.findAllBySurveyId(id).forEach(p -> deleteParticipation(p.getId()));
        questionRepo.findAllBySurveyId(id).forEach(q -> deleteQuestion(q.getId()));
        surveyRepo.deleteById(id);
    }

    // --- Questions ---
    public List<QuestionRes> listQuestions() { return questionRepo.findAll().stream().map(QuestionRes::from).toList(); }
    public QuestionRes getQuestion(Long id) { return QuestionRes.from(findQuestion(id)); }
    public QuestionRes createQuestion(QuestionCreateReq req) {
        Survey survey = findSurvey(req.surveyId());
        SurveyQuestion q = new SurveyQuestion();
        q.setSurvey(survey);
        q.setText(req.text().trim());
        q.setRequired(req.required());
        q.setAllowedOptionsJson(req.allowedOptionsJson().trim());
        return QuestionRes.from(questionRepo.save(q));
    }
    public QuestionRes patchQuestion(Long id, QuestionPatchReq req) {
        SurveyQuestion q = findQuestion(id);
        if (req.text() != null && !req.text().isBlank()) q.setText(req.text().trim());
        if (req.required() != null) q.setRequired(req.required());
        if (req.allowedOptionsJson() != null && !req.allowedOptionsJson().isBlank()) q.setAllowedOptionsJson(req.allowedOptionsJson().trim());
        return QuestionRes.from(questionRepo.save(q));
    }
    public void deleteQuestion(Long id) {
        findQuestion(id);
        answerRepo.deleteAll(answerRepo.findAllByQuestionId(id));
        questionRepo.deleteById(id);
    }

    // --- Participations ---
    public List<ParticipationRes> listParticipations() { return participationRepo.findAll().stream().map(ParticipationRes::from).toList(); }
    public ParticipationRes getParticipation(Long id) { return ParticipationRes.from(findParticipation(id)); }
    public ParticipationRes createParticipation(ParticipationCreateReq req) {
        Survey survey = findSurvey(req.surveyId());
        User respondent = findUser(req.respondentId());
        SurveyParticipation p = new SurveyParticipation();
        p.setSurvey(survey);
        p.setRespondent(respondent);
        ParticipationStatus status = req.status() != null ? req.status() : ParticipationStatus.IN_PROGRESS;
        p.setStatus(status);
        if (status == ParticipationStatus.SUBMITTED) p.setSubmittedAt(Instant.now());
        return ParticipationRes.from(participationRepo.save(p));
    }
    public ParticipationRes patchParticipation(Long id, ParticipationPatchReq req) {
        SurveyParticipation p = findParticipation(id);
        if (req.status() != null) {
            p.setStatus(req.status());
            if (req.status() == ParticipationStatus.SUBMITTED && p.getSubmittedAt() == null) {
                p.setSubmittedAt(Instant.now());
            }
        }
        return ParticipationRes.from(participationRepo.save(p));
    }
    public void deleteParticipation(Long id) {
        findParticipation(id);
        answerRepo.deleteAll(answerRepo.findAllByParticipationId(id));
        participationRepo.deleteById(id);
    }

    // --- Answers ---
    public List<AnswerRes> listAnswers() { return answerRepo.findAll().stream().map(AnswerRes::from).toList(); }
    public AnswerRes getAnswer(Long id) { return AnswerRes.from(findAnswer(id)); }
    public AnswerRes createAnswer(AnswerCreateReq req) {
        SurveyParticipation p = findParticipation(req.participationId());
        SurveyQuestion q = findQuestion(req.questionId());
        if (!p.getSurvey().getId().equals(q.getSurvey().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not belong to participation survey");
        }
        SurveyAnswer a = new SurveyAnswer();
        a.setParticipation(p);
        a.setQuestion(q);
        a.setSelectedValue(req.selectedValue().trim());
        return AnswerRes.from(answerRepo.save(a));
    }
    public AnswerRes patchAnswer(Long id, AnswerPatchReq req) {
        SurveyAnswer a = findAnswer(id);
        a.setSelectedValue(req.selectedValue().trim());
        return AnswerRes.from(answerRepo.save(a));
    }
    public void deleteAnswer(Long id) {
        findAnswer(id);
        answerRepo.deleteById(id);
    }

    private void validateDates(Instant start, Instant end) {
        if (end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endsAt must be after startsAt");
        }
    }
    private User findUser(Long id) { return userRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    private Survey findSurvey(Long id) { return surveyRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    private SurveyQuestion findQuestion(Long id) { return questionRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    private SurveyParticipation findParticipation(Long id) { return participationRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    private SurveyAnswer findAnswer(Long id) { return answerRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
}
