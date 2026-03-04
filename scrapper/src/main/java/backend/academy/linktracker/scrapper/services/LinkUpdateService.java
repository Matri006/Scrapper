package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.Item;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.entity.Link;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkUpdateService {
    private final GitHabClient gitHabClient;
    private final StackOverflowClient stackOverflowClient;

    private static final Pattern GITHUB_PATTERN =
        Pattern.compile("github\\.com/([^/]+)/([^/]+)");
    private static final Pattern STACKOVERFLOW_PATTERN =
        Pattern.compile("stackoverflow\\.com/questions/(\\d+)");

    public Optional<LocalDateTime> checkForUpdates(Link link){
        String url = link.getUrl();
        if (url.contains("github.com")) {
            return checkGitHub(link);
        } else if (url.contains("stackoverflow.com")) {
            return checkStackOverflow(link);
        } else {
            log.warn("Неподдерживаемый тип ссылки: {}", url);
            return Optional.empty();
        }
    }

    private Optional<LocalDateTime> checkGitHub(Link link){
        Matcher matcher = GITHUB_PATTERN.matcher(link.getUrl());
        if (!matcher.find()) {
            return Optional.empty();
        }

        String owner = matcher.group(1);
        String repo = matcher.group(2);

        Optional<GitHubResponse> response = gitHabClient.fetchRepository(owner, repo);

        return response.map(r -> {
            LocalDateTime updatedAt = LocalDateTime.parse(
                r.getUpdatedAt().replace("Z", ""),
                DateTimeFormatter.ISO_LOCAL_DATE_TIME
            );

            if (updatedAt.isAfter(link.getLastUpdated())) {
                log.atInfo()
                    .addKeyValue("url", link.getUrl())
                    .addKeyValue("oldDate", link.getLastUpdated())
                    .addKeyValue("newDate", updatedAt)
                    .log("Обнаружено обновление GitHub");

                return updatedAt;
            }
            return null;
        });
    }

    private Optional<LocalDateTime> checkStackOverflow(Link link){
        Matcher matcher = STACKOVERFLOW_PATTERN.matcher(link.getUrl());
        if (!matcher.find()) {
            return Optional.empty();
        }

        Long questionId = Long.parseLong(matcher.group(1));

        Optional<StackOverflowResponse> response = stackOverflowClient.fetchQuestion(questionId);

        return response.map(r -> {
            if (r.getItems() == null || r.getItems().isEmpty()) {
                return null;
            }

            Item item = r.getItems().get(0);
            Long lastActivity = item.getLastActivityDate();

            LocalDateTime updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(lastActivity),
                ZoneId.systemDefault()
            );

            if (updatedAt.isAfter(link.getLastUpdated())) {
                log.atInfo()
                    .addKeyValue("url", link.getUrl())
                    .addKeyValue("oldDate", link.getLastUpdated())
                    .addKeyValue("newDate", updatedAt)
                    .log("Обнаружено обновление StackOverflow");

                return updatedAt;
            }
            return null;
        });
    }
}
