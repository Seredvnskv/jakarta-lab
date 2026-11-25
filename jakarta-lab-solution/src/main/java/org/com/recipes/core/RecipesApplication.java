package org.com.recipes.core;

import jakarta.annotation.security.DeclareRoles;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.com.recipes.core.security.Roles;

@ApplicationPath("/api")
@DeclareRoles({Roles.ADMIN, Roles.USER})
public class RecipesApplication extends Application {
}
