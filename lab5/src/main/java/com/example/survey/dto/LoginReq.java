package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginReq(@NotBlank String username, @NotBlank String password, @Size(max = 255) String deviceId) {
    @Override
    public String toString() { return "LoginReq[username=" + username + "]"; }
}
