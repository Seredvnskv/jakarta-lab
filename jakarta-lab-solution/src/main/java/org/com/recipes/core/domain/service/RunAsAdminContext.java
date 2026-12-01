package org.com.recipes.core.domain.service;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RunAsAdminContext {

    public static final String USERNAME = "admin-service";

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    public void runAs(Runnable action) {
        ACTIVE.set(true);
        try {
            action.run();
        } finally {
            ACTIVE.remove();
        }
    }

    public boolean isActive() {
        return ACTIVE.get();
    }
}
