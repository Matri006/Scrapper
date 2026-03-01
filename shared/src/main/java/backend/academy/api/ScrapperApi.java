package backend.academy.api;

import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface ScrapperApi {
    @PostMapping("/api/scrapper/register-chat/{chatId}")
    void registerChat(@PathVariable("chatId") Long chatId);

    @DeleteMapping("/api/scrapper/remove-chat/{chatId}")
    void removeChat(@PathVariable("chatId") Long chatId);

    @GetMapping("/api/scrapper/get-links")
    ListLink getLinks(@RequestParam("chatId") Long chatId, @RequestParam(value = "tag", required = false) String tag);

    @PostMapping("/api/scrapper/add-link")
    AddLink addLink(@RequestParam("chatId") Long chatId, @RequestBody AddLink request);

    @DeleteMapping("/api/scrapper/remove-link")
    void removeLink(@RequestParam("chatId") Long chatId, @RequestBody RemoveLink request);
}
