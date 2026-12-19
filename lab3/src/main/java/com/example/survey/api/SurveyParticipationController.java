package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/survey-participations")
public class SurveyParticipationController {
    private final SurveyServices svc;
    public SurveyParticipationController(SurveyServices svc) { this.svc = svc; }

    @GetMapping public List<ParticipationRes> list() { return svc.listParticipations(); }
    @GetMapping("/{id}") public ParticipationRes get(@PathVariable Long id) { return svc.getParticipation(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ParticipationRes create(@Valid @RequestBody ParticipationCreateReq req) { return svc.createParticipation(req); }
    @PatchMapping("/{id}") public ParticipationRes patch(@PathVariable Long id, @Valid @RequestBody ParticipationPatchReq req) { return svc.patchParticipation(id, req); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { svc.deleteParticipation(id); }

    @PostMapping("/{id}/submit") public ParticipationRes submit(@PathVariable Long id) { return svc.submitParticipation(id); }
    @PostMapping("/{id}/reopen") public ParticipationRes reopen(@PathVariable Long id) { return svc.reopenParticipation(id); }
}
