package com.example.survey.dto;

import jakarta.validation.constraints.Size;

public record UserPatchReq(@Size(max = 100) String username, @Size(max = 150) String fullName) {}
