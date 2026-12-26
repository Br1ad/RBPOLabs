package com.example.survey.dto;

import com.example.survey.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateReq(
    @NotBlank @Size(max = 64) String username,
    @NotBlank @Size(max = 128) String fullName,
    @NotBlank @Size(min = 8, max = 72) String password,
    Role role,
    Boolean enabled,
    Boolean locked
) {}
