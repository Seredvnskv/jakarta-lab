package org.com.recipes.user.service;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.collection.CollectionRepresentation;
import org.com.recipes.core.security.CurrentUser;
import org.com.recipes.core.domain.service.ImageService;
import org.com.recipes.user.dto.CreateUserDto;
import org.com.recipes.user.dto.UpdateUserDto;
import org.com.recipes.user.dto.UserDto;
import org.com.recipes.user.entity.Role;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;
import org.com.recipes.user.mapper.UserMapper;
import org.com.recipes.user.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CurrentUser currentUser;
    private final Pbkdf2PasswordHash passwordHash;
    private final ImageService imageService;

    @Inject
    public UserService(UserRepository userRepository, UserMapper userMapper, CurrentUser currentUser, Pbkdf2PasswordHash passwordHash, ImageService imageService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.currentUser = currentUser;
        this.passwordHash = passwordHash;
        this.imageService = imageService;
    }

    public CollectionRepresentation<UserDto> findAll() {
        return CollectionRepresentation.of(userRepository.findAll().stream().map(userMapper::toDto).toList());
    }

    public List<String> findAllUsernames() {
        return userRepository.findAll().stream().map(User::getUsername).toList();
    }

    public Optional<UserDto> find(UserId id) {
        return userRepository.findById(id).map(this::checkAccess).map(userMapper::toDto);
    }

    public Optional<UserId> findIdByUsername(String username) {
        return userRepository.findByUsername(username).map(User::getId);
    }

    public boolean hasAvatar(String username) {
        return username != null && userRepository.findByUsername(username)
                .map(user -> user.getAvatar() != null)
                .orElse(false);
    }

    public UserDto create(CreateUserDto dto) {
        if (dto == null) {
            throw new InvalidArgumentException("Provided user is invalid");
        }
        validateUsername(dto.username());
        validatePassword(dto.password());

        User user = userMapper.toEntity(dto, hash(dto.password()));
        return userMapper.toDto(userRepository.save(user));
    }

    public UserDto update(UserId id, UpdateUserDto dto) {
        if (dto == null) {
            throw new InvalidArgumentException("Provided user is invalid");
        }

        User user = checkAccess(findUser(id));
        if (dto.role() != null && !currentUser.isAdmin()) {
            throw new ForbiddenException("Only an admin can change roles");
        }
        if (dto.username() != null && !dto.username().equals(user.getUsername())) {
            validateUsername(dto.username());
        }

        userMapper.updateEntity(dto, user);
        if (dto.password() != null) {
            validatePassword(dto.password());
            user.setPassword(hash(dto.password()));
        }
        if (dto.role() != null) {
            user.setRole(Role.from(dto.role()));
        }
        return userMapper.toDto(userRepository.update(user));
    }

    public void delete(UserId id) {
        checkAccess(findUser(id));
        userRepository.delete(id);
        imageService.delete(id);
    }

    public byte[] findAvatar(UserId id) {
        return userRepository.findAvatar(id);
    }

    public byte[] updateAvatar(UserId id, byte[] avatar) {
        checkAccess(findUser(id));
        byte[] saved = userRepository.updateAvatar(id, avatar);
        imageService.save(id, avatar);
        return saved;
    }

    public void deleteAvatar(UserId id) {
        checkAccess(findUser(id));
        userRepository.deleteAvatar(id);
        imageService.delete(id);
    }

    public String avatarMediaType(byte[] avatar) {
        return imageService.mediaType(avatar);
    }

    private User checkAccess(User user) {
        if (!currentUser.isAdmin() && !user.equals(currentUser.get())) {
            throw new ForbiddenException("User with id " + user.getId() + " is another user");
        }
        return user;
    }

    private User findUser(UserId id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    private void validateUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 20) {
            throw new InvalidArgumentException("Username must be between 3 and 20 characters");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new InvalidArgumentException("Username " + username + " is already taken");
        }
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new InvalidArgumentException("Password must be between 6 and 20 characters");
        }
    }

    private String hash(String password) {
        return passwordHash.generate(password.toCharArray());
    }
}
