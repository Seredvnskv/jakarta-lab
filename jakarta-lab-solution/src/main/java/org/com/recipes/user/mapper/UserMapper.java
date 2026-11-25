package org.com.recipes.user.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.com.recipes.user.dto.CreateUserDto;
import org.com.recipes.user.dto.UpdateUserDto;
import org.com.recipes.user.dto.UserDto;
import org.com.recipes.user.entity.Role;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;

import java.time.LocalDateTime;

@ApplicationScoped
public class UserMapper {

    public UserDto toDto(User user) {
        return new UserDto(
                user.getId().getId().toString(),
                user.getUsername(),
                Role.toString(user.getRole()),
                user.getRegistrationDate()
        );
    }

    public User toEntity(CreateUserDto dto, String passwordHash) {
        return User.builder()
                .id(UserId.generate())
                .username(dto.username())
                .password(passwordHash)
                .role(Role.USER)
                .registrationDate(LocalDateTime.now())
                .build();
    }

    public void updateEntity(UpdateUserDto dto, User user) {
        if (dto.username() != null) {
            user.setUsername(dto.username());
        }
    }
}
