package com.telekom.user_service.dto;

import com.telekom.user_service.entity.Role;
import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String name,
    String email,
    Role role,
    LocalDateTime createdAt
) {}
