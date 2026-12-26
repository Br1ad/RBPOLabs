package com.example.survey.dto;

import com.example.survey.domain.Role;

public record UserStatusReq(Boolean enabled, Role role) {}
