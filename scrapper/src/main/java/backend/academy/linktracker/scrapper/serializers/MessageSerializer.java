package backend.academy.linktracker.scrapper.serializers;

import backend.academy.dto.requests.LinkUpdate;

public interface MessageSerializer {
    byte[] serialize(LinkUpdate event);
}
