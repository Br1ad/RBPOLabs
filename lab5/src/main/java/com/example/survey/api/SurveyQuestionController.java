package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/survey-questions")
public class SurveyQuestionController {
    private final SurveyServices svc;
    public SurveyQuestionController(SurveyServices svc) { this.svc = svc; }

    @GetMapping public List<QuestionRes> list() { return svc.listQuestions(); }
    @GetMapping("/{id}") public QuestionRes get(@PathVariable Long id) { return svc.getQuestion(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    public QuestionRes create(@Valid @RequestBody QuestionCreateReq req) { return svc.createQuestion(req); }

    @PatchMapping("/{id}")
    @PreAuthorize("@accessGuard.canManageQuestion(#id)")
    public QuestionRes patch(@PathVariable Long id, @Valid @RequestBody QuestionPatchReq req) { return svc.patchQuestion(id, req); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canManageQuestion(#id)")
    public void delete(@PathVariable Long id) { svc.deleteQuestion(id); }
}
