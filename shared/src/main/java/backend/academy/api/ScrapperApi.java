package backend.academy.api;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

public interface ScrapperApi {
    @PostMapping("/tg-chat/{id}")
    void registerChat(@PathVariable("id") Long chatId);

    @DeleteMapping("/tg-chat/{id}")
    void removeChat(@PathVariable("id") Long chatId);

    @PostMapping("/links")
    AddLink addLink(@RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody AddLink request);

    @DeleteMapping("/links")
    void removeLink(@RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody RemoveLink request);

    @GetMapping("/links")
    ListLink getLinks(
            @RequestHeader("Tg-Chat-Id") Long chatId,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size);
}
