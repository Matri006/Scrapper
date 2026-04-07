package backend.academy.linktracker.scrapper.services.interfaces;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;

public interface MessageSender {
    void send(LinkUpdate update);
}
