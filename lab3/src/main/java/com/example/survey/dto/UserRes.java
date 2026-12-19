package com.example.survey.dto;

import com.example.survey.domain.User;
import java.time.Instant;

public record UserRes(Long id, String username, String fullName, Instant createdAt) {
    public static UserRes from(User u) {
        return new UserRes(u.getId(), u.getUsername(), u.getFullName(), u.getCreatedAt());
    }
}
