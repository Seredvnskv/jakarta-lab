package org.com.recipes.core.security;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.SecurityContext;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.domain.service.RunAsAdminContext;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.repository.UserRepository;

import java.security.Principal;

@ApplicationScoped
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class CurrentUser {

    private final SecurityContext securityContext;
    private final UserRepository userRepository;
    private final RunAsAdminContext runAsAdminContext;

    @Inject
    public CurrentUser(SecurityContext securityContext, UserRepository userRepository, RunAsAdminContext runAsAdminContext) {
        this.securityContext = securityContext;
        this.userRepository = userRepository;
        this.runAsAdminContext = runAsAdminContext;
    }

    public boolean isAdmin() {
        return runAsAdminContext.isActive() || securityContext.isCallerInRole(Roles.ADMIN);
    }

    public boolean isLoggedIn() {
        return securityContext.getCallerPrincipal() != null;
    }

    @Transactional
    public User get() {
        Principal principal = securityContext.getCallerPrincipal();
        if (principal == null) {
            throw new ForbiddenException("Not logged in");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ForbiddenException("Logged in user " + principal.getName() + " does not exist"));
    }
}
