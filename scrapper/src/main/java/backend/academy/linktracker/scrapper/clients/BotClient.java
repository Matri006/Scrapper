package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;

public interface BotClient {
    void sendUpdate(LinkUpdate update);
}
