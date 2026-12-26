package com.example.survey.api;

import com.example.survey.dto.*;
import com.example.survey.service.TokenPairService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class TokenController {
    private final AuthenticationManager authenticationManager;
    private final TokenPairService tokens;

    public TokenController(AuthenticationManager authenticationManager, TokenPairService tokens) {
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    public TokenPairRes login(@Valid @RequestBody LoginReq req) {
        Authentication auth = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(req.username(), req.password()));
        return tokens.issue(auth.getName(), req.deviceId());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPairRes register(@Valid @RequestBody RegisterReq req) { return tokens.register(req); }

    @PostMapping("/refresh")
    public TokenPairRes refresh(@Valid @RequestBody RefreshReq req) { return tokens.refresh(req.refreshToken()); }
}
