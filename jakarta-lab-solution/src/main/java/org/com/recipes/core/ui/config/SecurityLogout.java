package org.com.recipes.core.ui.config;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.identitystore.openid.IdentityToken;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Named
@RequestScoped
public class SecurityLogout {

    private static final String END_SESSION_ENDPOINT = "http://localhost:9090/connect/logout";
    private static final String POST_LOGOUT_REDIRECT_URI = "http://localhost:9080/";
    private static final String CLIENT_ID = "jakarta-lab";

    @Inject
    private OpenIdContext openIdContext;

    public void logoutAction() throws ServletException, IOException {
        ExternalContext context = FacesContext.getCurrentInstance().getExternalContext();

        IdentityToken idToken = openIdContext.getIdentityToken();
        String idTokenHint = idToken != null ? idToken.getToken() : null;

        ((HttpServletRequest) context.getRequest()).logout();
        context.invalidateSession();

        StringBuilder url = new StringBuilder(END_SESSION_ENDPOINT)
                .append("?client_id=").append(encode(CLIENT_ID))
                .append("&post_logout_redirect_uri=").append(encode(POST_LOGOUT_REDIRECT_URI));
        if (idTokenHint != null) {
            url.append("&id_token_hint=").append(encode(idTokenHint));
        }
        context.redirect(url.toString());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
