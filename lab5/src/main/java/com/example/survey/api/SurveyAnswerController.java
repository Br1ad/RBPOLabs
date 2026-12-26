package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/survey-answers")
public class SurveyAnswerController {
    private final SurveyServices svc;
    public SurveyAnswerController(SurveyServices svc) { this.svc = svc; }

    @GetMapping
    public List<AnswerRes> list(@RequestParam(required = false) Long userId) {
        return userId != null ? svc.listAnswersByUser(userId) : svc.listAnswers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessGuard.canAccessAnswer(#id)")
    public AnswerRes get(@PathVariable Long id) { return svc.getAnswer(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canAccessParticipation(#req.participationId())")
    public AnswerRes create(@Valid @RequestBody AnswerCreateReq req) { return svc.createAnswer(req); }

    @PatchMapping("/{id}")
    @PreAuthorize("@accessGuard.canAccessAnswer(#id)")
    public AnswerRes patch(@PathVariable Long id, @Valid @RequestBody AnswerPatchReq req) { return svc.patchAnswer(id, req); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canAccessAnswer(#id)")
    public void delete(@PathVariable Long id) { svc.deleteAnswer(id); }
}
