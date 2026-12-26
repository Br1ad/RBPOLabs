package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshReq(@NotBlank String refreshToken) {
    @Override
    public String toString() { return "RefreshReq[]"; }
}
