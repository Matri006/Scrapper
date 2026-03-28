package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LinkSheduler {
    private final LinkService linkService;
    private final LinkUpdateService updateService;
    private final BotClient botClient;

    private static final int PAGE_SIZE = 100;

    @Scheduled(fixedDelay = 60000)
    public void updateLinks() {
        log.info("Запуск проверки обновлений ссылок");

        int pageNumber = 0;
        Page<Link> page;

        do {
            Pageable pageable = PageRequest.of(pageNumber, PAGE_SIZE);
            page = linkService.getAllLinksWithPagination(pageable);

            for (Link link : page.getContent()) {
                try {
                    Optional<LocalDateTime> newDate = updateService.checkForUpdates(link);
                    newDate.ifPresent(date -> {
                        linkService.updateLastUpdated(link.getId(), date);
                        LinkUpdate update = new LinkUpdate(
                                link.getId(),
                                link.getUrl(),
                                "Обнаружено обновление по ссылке: " + link.getUrl(),
                                List.of(link.getChat().getId()));
                        botClient.sendUpdate(update);
                    });
                } catch (Exception e) {
                    log.error("Ошибка при проверке ссылки {}: {}", link.getUrl(), e.getMessage());
                }
            }

            pageNumber++;
        } while (page.hasNext());

        log.info("Проверка обновлений завершена");
    }
}
