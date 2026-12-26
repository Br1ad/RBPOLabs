package com.example.survey.service;

public class RefreshRejectedException extends RuntimeException {
    public RefreshRejectedException() { super("Invalid refresh token"); }
}
