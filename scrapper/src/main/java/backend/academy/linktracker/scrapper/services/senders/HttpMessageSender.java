package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.BotClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "http")
public class HttpMessageSender implements MessageSender {
    private final BotClient botClient;

    @Override
    public void send(LinkUpdate update){
        botClient.sendUpdate(update);
    }
}
