package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.security.Access;
import com.example.survey.service.SurveyServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final SurveyServices svc;
    private final Access access;

    public AuthController(SurveyServices svc, Access access) {
        this.svc = svc;
        this.access = access;
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) { return token; }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserRes register(@Valid @RequestBody UserCreateReq req) { return svc.register(req); }

    @GetMapping("/auth/me")
    public UserRes me() { return svc.getUser(access.myId()); }

    @PatchMapping("/admin/users/{id}")
    public UserRes status(@PathVariable Long id, @RequestBody UserStatusReq req) {
        return svc.changeStatus(id, req);
    }
}
