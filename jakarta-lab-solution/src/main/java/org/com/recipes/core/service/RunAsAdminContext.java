package org.com.recipes.core.service;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RunAsAdminContext {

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
