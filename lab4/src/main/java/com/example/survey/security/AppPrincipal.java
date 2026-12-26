package com.example.survey.security;

import com.example.survey.domain.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Instant;
import java.util.List;

public class AppPrincipal extends org.springframework.security.core.userdetails.User {
    private final Long id;

    public AppPrincipal(User u) {
        super(u.getUsername(), u.getPasswordHash(), u.isEnabled(), true, true,
              u.getLockedUntil() == null || u.getLockedUntil().isBefore(Instant.now()),
              List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
        this.id = u.getId();
    }

    public Long getId() { return id; }
}
