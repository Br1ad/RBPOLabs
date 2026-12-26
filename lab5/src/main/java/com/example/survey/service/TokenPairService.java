package com.example.survey.service;

import com.example.survey.domain.SessionStatus;
import com.example.survey.domain.User;
import com.example.survey.domain.UserSession;
import com.example.survey.dto.TokenPairRes;
import com.example.survey.dto.RegisterReq;
import com.example.survey.repo.UserRepo;
import com.example.survey.repo.UserSessionRepo;
import com.example.survey.token.InvalidTokenException;
import com.example.survey.token.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TokenPairService {
    private final JwtService jwt;
    private final UserRepo users;
    private final UserSessionRepo sessions;
    private final SurveyServices surveys;

    public TokenPairService(JwtService jwt, UserRepo users, UserSessionRepo sessions, SurveyServices surveys) {
        this.jwt = jwt;
        this.users = users;
        this.sessions = sessions;
        this.surveys = surveys;
    }

    /** Вызывается только после успешной проверки пароля. */
    @Transactional
    public TokenPairRes issue(String username, String deviceId) {
        User user = users.findByUsername(username).orElseThrow();
        return newSession(user.getUsername(), deviceId);
    }

    /** Учётная запись и сессия создаются в одной транзакции. */
    @Transactional
    public TokenPairRes register(RegisterReq req) {
        return newSession(surveys.registerUser(req).username(), req.deviceId());
    }

    // noRollbackFor: статус REVOKED сохраняется, хотя клиент получает отказ
    @Transactional(noRollbackFor = RefreshRejectedException.class)
    public TokenPairRes refresh(String refreshToken) {
        String subject;
        try {
            subject = jwt.validateRefresh(refreshToken);
        } catch (InvalidTokenException e) {
            throw new RefreshRejectedException();
        }
        UserSession old = sessions.findByRefreshToken(refreshToken).orElseThrow(RefreshRejectedException::new);
        boolean notExpired = old.getRefreshTokenExpiry().isAfter(Instant.now());

        if (old.getStatus() == SessionStatus.USED && notExpired) {
            old.setStatus(SessionStatus.REVOKED);
            throw new RefreshRejectedException();
        }
        boolean userAllowed = users.findByUsername(old.getUsername())
            .map(u -> u.isEnabled() && !u.isLocked())
            .orElse(false);
        if (!userAllowed || !subject.equals(old.getUsername())
                || old.getStatus() != SessionStatus.ACTIVE || !notExpired) {
            throw new RefreshRejectedException();
        }
        old.setStatus(SessionStatus.USED);
        return newSession(old.getUsername(), old.getDeviceId());
    }

    private TokenPairRes newSession(String username, String deviceId) {
        JwtService.Issued access = jwt.createAccess(username);
        JwtService.Issued refresh = jwt.createRefresh(username);
        sessions.saveAndFlush(new UserSession(username, deviceId,
            access.token(), access.expiresAt(), refresh.token(), refresh.expiresAt()));
        return new TokenPairRes(access.token(), refresh.token());
    }
}
