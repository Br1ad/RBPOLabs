package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record UserPatchReq(
    @jakarta.validation.constraints.Pattern(regexp = "[A-Za-z0-9_.-]{3,64}") String username,
    @Size(max = 128) String fullName
) {}
