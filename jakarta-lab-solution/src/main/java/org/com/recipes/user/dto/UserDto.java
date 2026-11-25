package org.com.recipes.user.dto;

import java.time.LocalDateTime;

public record UserDto(String id, String username, String role, LocalDateTime registrationDate) {
}
