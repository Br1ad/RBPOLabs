package com.example.survey.dto;

import com.example.survey.domain.Role;
import com.example.survey.domain.User;
import java.time.Instant;

public record UserRes(
    Long id,
    String username,
    String fullName,
    Role role,
    boolean enabled,
    boolean locked,
    Instant createdAt
) {
    public static UserRes from(User u) {
        return new UserRes(
            u.getId(),
            u.getUsername(),
            u.getFullName(),
            u.getRole(),
            u.isEnabled(),
            u.isLocked(),
            u.getCreatedAt()
        );
    }
}
