package cz.vis.domain.security;

import cz.vis.domain.model.Role;
import cz.vis.domain.model.User;
import lombok.Getter;

public class CurrentUser {

    @Getter
    private User user;

    public void login(User user) {
        this.user = user;
    }

    public void logout() {
        user = null;
    }

    public boolean isLoggedIn() {
        return user != null;
    }

    public User requireLoggedInUser() {
        if (!isLoggedIn()) {
            throw new SecurityException("User is not logged in.");
        }
        return user;
    }

    public void requireAdmin() {
        if (requireLoggedInUser().getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied.");
        }
    }
}
