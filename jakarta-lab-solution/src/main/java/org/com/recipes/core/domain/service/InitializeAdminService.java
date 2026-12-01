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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;

@Startup
@Singleton
@Log
public class InitializeAdminService {
    private UserRepository userRepository;
    private Pbkdf2PasswordHash passwordHash;
    private ImageService imageService;

    @Inject
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Inject
    public void setPasswordHash(Pbkdf2PasswordHash passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Inject
    public void setImageService(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostConstruct
    @SneakyThrows
    public void init() {
        if (userRepository.findByUsername(RunAsAdminContext.USERNAME).isEmpty()) {
            log.info("Initializing admin service user.");
            byte[] avatar = loadAvatar();
            User admin = User.builder()
                    .id(UserId.generate())
                    .username(RunAsAdminContext.USERNAME)
                    .password(passwordHash.generate(RunAsAdminContext.USERNAME.toCharArray()))
                    .role(Role.ADMIN)
                    .registrationDate(LocalDateTime.now())
                    .avatar(avatar)
                    .build();

            userRepository.save(admin);
            imageService.save(admin.getId(), avatar);
        }
        else {
            log.info("Admin service user already initialized.");
        }
    }

    private static byte[] loadAvatar() {
        try (InputStream input = InitializeAdminService.class.getResourceAsStream("/avatars/" + "admin-service.jpg")) {
            if (input == null) {
                throw new IllegalStateException("Avatar /avatars/" + "admin-service.jpg" + " not found in resources");
            }
            return input.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read avatar /avatars/" + "admin-service.jpg", e);
        }
    }
}
