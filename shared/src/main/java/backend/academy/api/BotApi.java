package backend.academy.api;

import backend.academy.dto.requests.LinkUpdate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface BotApi {
    @PostMapping("api/bot/updates")
    void sendUpdate(@RequestBody LinkUpdate linkUpdate);
}
