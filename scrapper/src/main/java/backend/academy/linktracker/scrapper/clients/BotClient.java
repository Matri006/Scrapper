package backend.academy.linktracker.scrapper.clients;

import backend.academy.dto.requests.LinkUpdate;

public interface BotClient {
    void sendUpdate(LinkUpdate update);
}
