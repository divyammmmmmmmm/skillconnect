package com.skillconnect.enrollment.security;

public record UserPrincipal(Long userId, String email, String role) {}
