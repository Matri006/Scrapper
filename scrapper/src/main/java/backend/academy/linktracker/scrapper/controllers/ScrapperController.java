package backend.academy.linktracker.scrapper.controllers;

import backend.academy.api.ScrapperApi;
import backend.academy.dto.requests.AddLink;
import backend.academy.dto.requests.RemoveLink;
import backend.academy.dto.responses.ListLink;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import backend.academy.linktracker.scrapper.services.interfaces.ChatService;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;

@RestController
@Slf4j
@RequiredArgsConstructor
public class ScrapperController implements ScrapperApi {
    private final ChatService chatService;
    private final LinkService linkService;

    @Override
    public void registerChat(Long chatId) {
        chatService.register(chatId);
        log.atInfo().setMessage("Чат зарегистрирован").log();
    }

    @Override
    public void removeChat(Long chatId) {
        chatService.remove(chatId);
        log.atInfo().setMessage("Чат удалён").log();
    }

    @Override
    public ListLink getLinks(Long chatId, String tag) {
        log.atInfo()
                .setMessage("Получены ссылки для чата")
                .addKeyValue("chat", chatId)
                .addKeyValue("tag", tag)
                .log();
        return linkService.getLinks(chatId, tag);
    }

    @Override
    public AddLink addLink(Long chatId, AddLink request) {
        log.atInfo()
                .setMessage("Добавлена ссылка")
                .addKeyValue("chat", chatId)
                .addKeyValue("request", request)
                .log();
        return linkService.addLink(chatId, request);
    }

    @Override
    public void removeLink(Long chatId, RemoveLink request) {
        log.atInfo()
                .setMessage("Удалена ссылка")
                .addKeyValue("chat", chatId)
                .addKeyValue("request", request)
                .log();
        linkService.removeLink(chatId, request);
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleRuntimeException(RuntimeException e) {
        log.error("Ошибка: {}", e.getMessage());
        return e.getMessage();
    }
}
