package com.example.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateReq(@NotBlank @Size(max = 100) String username, @NotBlank @Size(max = 150) String fullName) {}
