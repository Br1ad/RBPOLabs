package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {
    private final SurveyServices svc;
    public SurveyController(SurveyServices svc) { this.svc = svc; }

    @GetMapping public List<SurveyRes> list() { return svc.listSurveys(); }
    @GetMapping("/{id}") public SurveyRes get(@PathVariable Long id) { return svc.getSurvey(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public SurveyRes create(@Valid @RequestBody SurveyCreateReq req) { return svc.createSurvey(req); }
    @PatchMapping("/{id}") public SurveyRes patch(@PathVariable Long id, @Valid @RequestBody SurveyPatchReq req) { return svc.patchSurvey(id, req); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { svc.deleteSurvey(id); }

    @PostMapping("/{id}/publish") public SurveyRes publish(@PathVariable Long id) { return svc.publishSurvey(id); }
    @PostMapping("/{id}/close") public SurveyRes close(@PathVariable Long id) { return svc.closeSurvey(id); }
    @PostMapping("/{id}/clone") @ResponseStatus(HttpStatus.CREATED) public SurveyRes cloneSurvey(@PathVariable Long id) { return svc.cloneSurvey(id); }
}
