package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterReq(
    @NotBlank @Size(min = 3, max = 64) String username,
    @NotBlank @Size(min = 2, max = 128) String fullName,
    @NotBlank @Size(min = 8, max = 72) String password,
    @Size(max = 255) String deviceId
) {}
