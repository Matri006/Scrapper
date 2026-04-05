package backend.academy.linktracker.scrapper.services.interfaces;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;

public interface MessageSender {
    public void send (LinkUpdate update);
}
