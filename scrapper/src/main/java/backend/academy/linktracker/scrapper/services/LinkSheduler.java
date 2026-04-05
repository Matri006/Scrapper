package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.formatter.UpdateMessageFormatter;
import backend.academy.linktracker.scrapper.services.interfaces.LinkService;
import backend.academy.linktracker.scrapper.services.interfaces.MessageSender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final MessageSender messageSender;
    private final UpdateMessageFormatter messageFormatter;

    @Value("${app.scrapper.batch.size:200}")
    private int batchSize;

    @Value("${app.scrapper.threads.count:4}")
    private int threadsCount;

    private ExecutorService executorService;

    @PostConstruct
    public void init() {
        executorService = Executors.newFixedThreadPool(threadsCount);
        log.info("Инициализирован пул потоков: {}", threadsCount);
    }

    @PreDestroy
    public void destroy() {
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Scheduled(fixedDelayString = "${app.scrapper.scheduler.interval:60000}")
    public void updateLinks() {
        log.info("Запуск проверки обновлений");

        List<Link> allLinks = getAllLinksFromDatabase();

        if (allLinks.isEmpty()) {
            log.info("Нет ссылок");
            return;
        }

        List<List<Link>> batches = partitionLinks(allLinks, batchSize);

        Map<Long, List<String>> failedLinksByChat = new HashMap<>();

        for (List<Link> batch : batches) {
            Map<Long, List<String>> batchResult = threadsCount > 1
                ? processBatchParallel(batch)
                : processBatchSequential(batch);

            batchResult.forEach((chatId, links) ->
                failedLinksByChat
                    .computeIfAbsent(chatId, k -> new ArrayList<>())
                    .addAll(links)
            );
        }
        sendFailedLinks(failedLinksByChat);

        log.info("Проверка завершена");
    }

    private List<Link> getAllLinksFromDatabase() {
        List<Link> allLinks = new ArrayList<>();
        int pageNumber = 0;

        Page<Link> page;

        do {
            Pageable pageable = PageRequest.of(pageNumber, batchSize);
            page = linkService.getAllLinksWithPagination(pageable);
            allLinks.addAll(page.getContent());
            pageNumber++;
        } while (page.hasNext());

        return allLinks;
    }

    private static List<List<Link>> partitionLinks(List<Link> links, int size) {
        List<List<Link>> result = new ArrayList<>();

        for (int i = 0; i < links.size(); i += size) {
            result.add(links.subList(i, Math.min(i + size, links.size())));
        }

        return result;
    }

    private Map<Long, List<String>> processBatchSequential(List<Link> batch) {
        Map<Long, List<String>> failed = new HashMap<>();

        for (Link link : batch) {
            try {
                processSingleLink(link);
            } catch (Exception e) {
                log.error("Ошибка ссылки: {}", link.getUrl(), e);
                failed.computeIfAbsent(link.getChat().getId(), k -> new ArrayList<>())
                    .add(link.getUrl());
            }
        }

        return failed;
    }

    private Map<Long, List<String>> processBatchParallel(List<Link> batch) {
        List<List<Link>> partitions = partitionLinks(batch, Math.max(1, batch.size() / threadsCount));

        List<CompletableFuture<Map<Long, List<String>>>> futures = partitions.stream()
            .map(part -> CompletableFuture.supplyAsync(() -> processBatchSequential(part), executorService))
            .toList();

        return futures.stream()
            .map(CompletableFuture::join)
            .flatMap(map -> map.entrySet().stream())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> {
                    a.addAll(b);
                    return a;
                }
            ));
    }

    private void processSingleLink(Link link) {
        log.info("Проверка: {}", link.getUrl());

        Optional<UpdateDetails> updateDetails = updateService.checkForUpdatesWithDetails(link);

        if (updateDetails.isEmpty()) {
            log.info("Обновлений нет: {}", link.getUrl());
            return;
        }

        UpdateDetails details = updateDetails.get();

        linkService.updateLastUpdated(link.getId(), details.getCreatedAt());

        String message = messageFormatter.format(details);

        messageSender.send(new LinkUpdate(
            link.getId(),
            link.getUrl(),
            message,
            details.getChatId()
        ));
    }

    private void sendFailedLinks(Map<Long, List<String>> failedLinksByChat) {
        if (failedLinksByChat.isEmpty()) return;

        failedLinksByChat.forEach((chatId, links) -> {
            String message = "Не удалось обработать ссылки:\n\n" +
                links.stream()
                    .map(l -> "• " + l)
                    .collect(Collectors.joining("\n"));

            messageSender.send(new LinkUpdate(
                null,
                null,
                message,
                chatId
            ));
        });
    }
}
