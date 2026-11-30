package org.com.recipes.core.domain.chat;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.faces.push.Push;
import jakarta.faces.push.PushContext;
import jakarta.inject.Inject;
import org.com.recipes.user.service.UserService;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class ChatMessageListener {
    @Inject
    @Push(channel = "chat")
    private PushContext chat;

    @Inject
    private UserService userService;

    public void onMessage(@Observes ChatMessage message) {
        Map<String, Object> payload = Map.of(
                "from", message.from(),
                "text", message.text()
        );

        Set<String> recipients = message.to() == null
                ? new HashSet<>(userService.findAllUsernames())
                : new HashSet<>(Set.of(message.to(), message.from()));
        chat.send(payload, recipients);
    }
}
