package com.example.survey.security;

import com.example.survey.repo.UserRepo;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

// 5 неверных паролей подряд блокируют учётную запись на 15 минут
@Component
public class LoginAttemptListener {
    private static final int MAX_ATTEMPTS = 5;
    private final UserRepo users;

    public LoginAttemptListener(UserRepo users) { this.users = users; }

    @EventListener
    @Transactional
    public void onFailure(AuthenticationFailureBadCredentialsEvent e) {
        users.findByUsernameIgnoreCase(e.getAuthentication().getName()).ifPresent(u -> {
            u.setFailedAttempts(u.getFailedAttempts() + 1);
            if (u.getFailedAttempts() >= MAX_ATTEMPTS) {
                u.setLockedUntil(Instant.now().plus(Duration.ofMinutes(15)));
                u.setFailedAttempts(0);
            }
        });
    }

    @EventListener
    @Transactional
    public void onSuccess(AuthenticationSuccessEvent e) {
        users.findByUsernameIgnoreCase(e.getAuthentication().getName()).ifPresent(u -> {
            u.setFailedAttempts(0);
            u.setLockedUntil(null);
        });
    }
}
