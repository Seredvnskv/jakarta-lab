package org.com.recipes.user.view;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.NoArgsConstructor;
import org.com.recipes.core.security.CurrentUser;
import org.com.recipes.user.entity.User;

@Named
@RequestScoped
@NoArgsConstructor
public class LoggedUserView {
    private CurrentUser currentUser;
    private User user;

    @Inject
    public LoggedUserView(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    public String getId() {
        return getUser() != null ? user.getId().getId().toString() : null;
    }

    public String getUsername() {
        return getUser() != null ? user.getUsername() : null;
    }

    public boolean isHasAvatar() {
        return getUser() != null && user.getAvatar() != null;
    }

    private User getUser() {
        if (user == null && currentUser.isLoggedIn()) {
            user = currentUser.get();
        }
        return user;
    }
}
