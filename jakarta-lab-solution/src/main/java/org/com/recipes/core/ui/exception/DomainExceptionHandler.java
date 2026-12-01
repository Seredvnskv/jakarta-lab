package org.com.recipes.core.ui.exception;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ExceptionQueuedEvent;
import org.com.recipes.core.exception.impl.ConflictException;
import org.com.recipes.core.exception.impl.ForbiddenException;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.exception.mapper.ErrorMessage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

public class DomainExceptionHandler extends ExceptionHandlerWrapper {
    private static final String MESSAGES_ID = "globalMessages";
    private static final String MESSAGES_BUNDLE = "messages";

    private static final Map<Class<? extends Throwable>, ErrorMessage> MESSAGE_KEYS = Map.of(
            NotFoundException.class, new ErrorMessage(404, "error.notFound"),
            ForbiddenException.class, new ErrorMessage(403, "error.forbidden"),
            InvalidArgumentException.class, new ErrorMessage(400, "error.invalidArgument"),
            ConflictException.class, new ErrorMessage(409, "error.conflict")
    );

    public DomainExceptionHandler(ExceptionHandler wrapped) {
        super(wrapped);
    }

    @Override
    public void handle() {
        FacesContext context = FacesContext.getCurrentInstance();
        Iterator<ExceptionQueuedEvent> events = getUnhandledExceptionQueuedEvents().iterator();
        while (events.hasNext()) {
            Optional<ErrorMessage> message = findMessage(events.next().getContext().getException());
            if (message.isPresent()) {
                if (context.isPostback()) {
                    addMessage(context, message.get());
                } else {
                    sendError(context, message.get());
                }
                events.remove();
            }
        }
        getWrapped().handle();
    }

    private void addMessage(FacesContext context, ErrorMessage message) {
        ResourceBundle bundle = context.getApplication().getResourceBundle(context, MESSAGES_BUNDLE);
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                bundle.getString(message.message()), null));
        if (context.getPartialViewContext().isAjaxRequest()) {
            context.getPartialViewContext().getRenderIds().add(MESSAGES_ID);
        }
    }

    private void sendError(FacesContext context, ErrorMessage message) {
        try {
            context.getExternalContext().responseSendError(message.status(), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        context.responseComplete();
    }

    private Optional<ErrorMessage> findMessage(Throwable exception) {
        for (Throwable t = exception; t != null; t = t.getCause() == t ? null : t.getCause()) {
            for (Map.Entry<Class<? extends Throwable>, ErrorMessage> entry : MESSAGE_KEYS.entrySet()) {
                if (entry.getKey().isInstance(t)) {
                    return Optional.of(entry.getValue());
                }
            }
        }
        return Optional.empty();
    }
}
