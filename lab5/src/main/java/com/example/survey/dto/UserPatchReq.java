package com.example.survey.dto;

import com.example.survey.domain.Role;
import jakarta.validation.constraints.Size;

public record UserPatchReq(
    @Size(max = 64) String username,
    @Size(max = 128) String fullName,
    @Size(min = 8, max = 72) String password,
    Role role,
    Boolean enabled,
    Boolean locked
) {}
