package com.example.survey.dto;

import jakarta.validation.constraints.*;

// Поля role здесь нет намеренно: получить повышенные права при регистрации нельзя
public record UserCreateReq(
    @NotBlank @Pattern(regexp = "[A-Za-z0-9_.-]{3,64}") String username,
    @NotBlank @Size(max = 128) String fullName,
    @NotNull @Pattern(
        regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9])[!-~]{8,64}",
        message = "8-64 characters: upper and lower case latin letters, digit, special character")
    String password
) {
    @Override
    public String toString() {
        return "UserCreateReq[username=" + username + "]";
    }
}
