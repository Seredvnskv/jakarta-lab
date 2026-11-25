package org.com.recipes.core.chat;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.event.Event;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.com.recipes.user.service.UserService;

import java.io.Serializable;
import java.util.List;

@Named
@RequestScoped
public class ChatView implements Serializable {

    @Inject
    private Event<ChatMessage> messageEvent;

    @Inject
    private UserService userService;

    @Inject
    private SecurityContext securityContext;

    @Getter
    @Setter
    private String to;

    @Getter
    @Setter
    private String text;

    public List<String> getUsernames() {
        String me = securityContext.getCallerPrincipal().getName();
        return userService.findAllUsernames().stream().filter(username -> !username.equals(me)).sorted().toList();
    }

    public void sendMessage() {
        String from = securityContext.getCallerPrincipal().getName();
        String recipient = to == null || to.isBlank() ? null : to;
        messageEvent.fire(new ChatMessage(from, recipient, text));
        text = null;
    }
}
