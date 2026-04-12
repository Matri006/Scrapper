package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;

public interface MessageSender {
    void send(LinkUpdate update);
}
