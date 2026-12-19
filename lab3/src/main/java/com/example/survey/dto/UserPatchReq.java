package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record UserPatchReq(
    @Size(max = 64) String username,
    @Size(max = 128) String fullName
) {}
