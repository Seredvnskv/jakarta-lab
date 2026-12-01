package org.com.recipes.core.ui.config;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Locale;

@Named
@SessionScoped
@NoArgsConstructor
public class LanguageConfig implements Serializable {
    private Locale locale;

    public Locale getLocale() {
        if (locale == null) {
            locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
        }
        return locale;
    }

    public String toggle() {
        return change("pl".equals(getLocale().getLanguage()) ? "en" : "pl");
    }

    public String change(String code) {
        locale = Locale.forLanguageTag(code);
        FacesContext context = FacesContext.getCurrentInstance();
        context.getViewRoot().setLocale(locale);
        return context.getViewRoot().getViewId() + "?faces-redirect=true&includeViewParams=true";
    }
}
