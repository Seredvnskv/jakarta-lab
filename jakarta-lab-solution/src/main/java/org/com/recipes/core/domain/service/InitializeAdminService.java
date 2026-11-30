package org.com.recipes.core.domain.service;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import lombok.SneakyThrows;
import lombok.extern.java.Log;
import org.com.recipes.user.entity.Role;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.repository.UserRepository;

import java.time.LocalDateTime;

@Startup
@Singleton
@Log
public class InitializeAdminService {
    private UserRepository userRepository;
    private Pbkdf2PasswordHash passwordHash;

    @Inject
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Inject
    public void setPasswordHash(Pbkdf2PasswordHash passwordHash) {
        this.passwordHash = passwordHash;
    }

    @PostConstruct
    @SneakyThrows
    public void init() {
        if (userRepository.findByUsername("admin-service").isEmpty()) {
            log.info("Initializing admin service user.");
            User admin = User.builder()
                    .id(UserId.generate())
                    .username("admin-service")
                    .password(passwordHash.generate("admin-service".toCharArray()))
                    .role(Role.ADMIN)
                    .registrationDate(LocalDateTime.now())
                    .build();
            userRepository.save(admin);
        }
        else {
            log.info("Admin service user already initialized.");
        }
    }
}
