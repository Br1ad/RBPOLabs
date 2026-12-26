package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final SurveyServices svc;
    public UserController(SurveyServices svc) { this.svc = svc; }

    @GetMapping public List<UserRes> list() { return svc.listUsers(); }
    @GetMapping("/{id}") public UserRes get(@PathVariable Long id) { return svc.getUser(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserRes create(@Valid @RequestBody UserCreateReq req) { return svc.createUser(req); }
    @PatchMapping("/{id}") public UserRes patch(@PathVariable Long id, @Valid @RequestBody UserPatchReq req) { return svc.patchUser(id, req); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { svc.deleteUser(id); }
}
