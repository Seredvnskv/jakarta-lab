package org.com.recipes.core.security.jwt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Vetoed;

import java.net.URI;

@Vetoed
@ApplicationScoped
public class JwtAuthMechanismConfig extends JwtAuthMechanism {
    public JwtAuthMechanismConfig() {
        super("http://localhost:9090", "jakarta-lab", URI.create("http://localhost:9090/oauth2/jwks"));
    }
}
