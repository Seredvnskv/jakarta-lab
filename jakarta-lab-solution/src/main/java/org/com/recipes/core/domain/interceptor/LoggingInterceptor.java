package org.com.recipes.core.domain.interceptor;

import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.security.enterprise.SecurityContext;
import lombok.extern.java.Log;
import org.com.recipes.recipe.dto.RecipeDto;
import org.com.recipes.recipe.entity.id.RecipeId;

@Logged
@Interceptor
@Log
public class LoggingInterceptor {

    @Inject
    private SecurityContext securityContext;

    @AroundInvoke
    public Object aroundInvoke(final InvocationContext invocationContext) throws Exception {
        final String action = invocationContext.getMethod().getAnnotation(Logged.class).value();
        final String user = securityContext.getCallerPrincipal().getName();
        String resource = null;

        for (Object o : invocationContext.getParameters()) {
            if (o instanceof RecipeId id) { resource = id.getId().toString(); }
        }

        Object result = invocationContext.proceed();

        if (resource == null && result instanceof RecipeDto dto) {
            resource = dto.id();
        }

        log.info(String.format("User %s %s a resource of id %s", user, action, resource));

        return result;
    }
}
