package backend.academy.linktracker.scrapper.services.senders;

import backend.academy.dto.requests.LinkUpdate;

public interface MessageSender {
    void send(LinkUpdate update);
}
