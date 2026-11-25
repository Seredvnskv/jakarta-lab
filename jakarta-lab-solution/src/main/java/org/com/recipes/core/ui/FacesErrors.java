package org.com.recipes.core.ui;

import jakarta.faces.context.FacesContext;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.exception.impl.NotFoundException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Supplier;

public final class FacesErrors {

    private FacesErrors() {
    }

    public static <T> T loadOrSendError(Supplier<T> loader) {
        try {
            T value = loader.get();
            if (value == null) {
                send(404, "Not found");
            }
            return value;
        } catch (ForbiddenException e) {
            send(403, e.getMessage());
        } catch (NotFoundException | IllegalArgumentException e) {
            send(404, e.getMessage());
        }
        return null;
    }

    public static void send(int status, String message) {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            context.getExternalContext().responseSendError(status, message);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        context.responseComplete();
    }
}
