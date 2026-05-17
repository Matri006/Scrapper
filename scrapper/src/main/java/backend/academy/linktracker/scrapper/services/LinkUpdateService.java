package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.clients.GitHabClient;
import backend.academy.linktracker.scrapper.clients.ResilientGitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.dto.Item;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.dto.Type;
import backend.academy.linktracker.scrapper.dto.UpdateDetails;
import backend.academy.linktracker.scrapper.entity.Link;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkUpdateService {
    private final ResilientGitHubClient gitHabClient;
    private final StackOverflowClient stackOverflowClient;

    private static final Pattern GITHUB_PATTERN = Pattern.compile("github\\.com/([^/]+)/([^/]+)");
    private static final Pattern STACKOVERFLOW_PATTERN = Pattern.compile("stackoverflow\\.com/questions/(\\d+)");
    private static final DateTimeFormatter GITHUB_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Optional<LocalDateTime> checkForUpdates(Link link) {
        String url = link.getUrl();
        if (isGitHubLink(url)) {
            return checkGitHub(link);
        } else if (isStackOverflowLink(url)) {
            return checkStackOverflow(link);
        } else {
            logUnsupportedLink(url);
            return Optional.empty();
        }
    }

    public Optional<UpdateDetails> checkForUpdatesWithDetails(Link link) {
        String url = link.getUrl();
        if (isGitHubLink(url)) {
            return checkGitHubWithDetails(link);
        } else if (isStackOverflowLink(url)) {
            return checkStackOverflowWithDetails(link);
        } else {
            logUnsupportedLink(url);
            return Optional.empty();
        }
    }

    private Optional<UpdateDetails> checkGitHubWithDetails(Link link) {
        return extractGitHubOwnerAndRepo(link.getUrl())
                .map(ownerAndRepo -> {
                    String owner = ownerAndRepo[0];
                    String repo = ownerAndRepo[1];

                    Optional<UpdateDetails> issueUpdate = checkNewIssues(link, owner, repo);
                    if (issueUpdate.isPresent()) {
                        return issueUpdate;
                    }

                    return checkNewPullRequests(link, owner, repo);
                })
                .orElseGet(() -> {
                    log.warn("Не удалось распарсить GitHub ссылку: {}", link.getUrl());
                    return Optional.empty();
                });
    }

    private Optional<UpdateDetails> checkNewIssues(Link link, String owner, String repo) {
        log.debug("Проверка новых Issue для {}/{}", owner, repo);

        return gitHabClient.fetchIssues(owner, repo).flatMap(issues -> issues.stream()
                .filter(issue -> {
                    LocalDateTime createdAt = parseGitHubDate(issue.getCreatedAt());
                    return isNewerThanLastUpdate(createdAt, link.getLastUpdated());
                })
                .findFirst()
                .map(issue -> new UpdateDetails(
                        Type.ISSUE,
                        issue.getTitle(),
                        issue.getUser().getLogin(),
                        parseGitHubDate(issue.getCreatedAt()),
                        issue.getBody(),
                        link.getChat().getId())));
    }

    private Optional<LocalDateTime> checkGitHub(Link link) {
        return extractGitHubOwnerAndRepo(link.getUrl())
                .flatMap(ownerAndRepo -> fetchGitHubRepository(ownerAndRepo[0], ownerAndRepo[1]))
                .flatMap(response -> processGitHubResponse(link, response));
    }

    private Optional<UpdateDetails> checkNewPullRequests(Link link, String owner, String repo) {
        log.debug("Проверка новых Pull Request для {}/{}", owner, repo);
        return gitHabClient.fetchPullRequests(owner, repo).flatMap(pullRequests -> pullRequests.stream()
                .filter(pr -> {
                    LocalDateTime createdAt = parseGitHubDate(pr.getCreatedAt());
                    return isNewerThanLastUpdate(createdAt, link.getLastUpdated());
                })
                .max(Comparator.comparing(pr -> parseGitHubDate(pr.getCreatedAt())))
                .map(pr -> new UpdateDetails(
                        Type.PR,
                        pr.getTitle(),
                        pr.getUser().getLogin(),
                        parseGitHubDate(pr.getCreatedAt()),
                        pr.getBody(),
                        link.getChat().getId())));
    }

    private Optional<UpdateDetails> checkStackOverflowWithDetails(Link link) {
        return extractQuestionId(link.getUrl()).flatMap(questionId -> {
            Optional<UpdateDetails> answerUpdate = checkNewAnswers(link, questionId);
            if (answerUpdate.isPresent()) {
                return answerUpdate;
            }
            return checkNewComments(link, questionId);
        });
    }

    private Optional<UpdateDetails> checkNewAnswers(Link link, Long questionId) {
        log.debug("Проверка новых ответов для вопроса {}", questionId);

        return stackOverflowClient.fetchAnswers(questionId).flatMap(answers -> answers.stream()
                .filter(answer -> {
                    LocalDateTime creationDate = convertEpochToLocalDateTime(answer.getCreationDate());
                    return isNewerThanLastUpdate(creationDate, link.getLastUpdated());
                })
                .max(Comparator.comparing(answer -> convertEpochToLocalDateTime(answer.getCreationDate())))
                .map(answer -> new UpdateDetails(
                        Type.ANSWER,
                        "Ответ от пользователя " + answer.getOwner(),
                        answer.getOwner().getDisplayName(),
                        convertEpochToLocalDateTime(answer.getCreationDate()),
                        answer.getBody(),
                        link.getChat().getId())));
    }

    private Optional<UpdateDetails> checkNewComments(Link link, Long questionId) {
        log.debug("Проверка новых комментариев для вопроса {}", questionId);
        return stackOverflowClient.fetchComments(questionId).flatMap(comments -> comments.stream()
                .filter(comment -> {
                    LocalDateTime creationDate = convertEpochToLocalDateTime(comment.getCreationDate());
                    return isNewerThanLastUpdate(creationDate, link.getLastUpdated());
                })
                .max(Comparator.comparing(comment -> convertEpochToLocalDateTime(comment.getCreationDate())))
                .map(comment -> new UpdateDetails(
                        Type.COMMENT,
                        "Комментарий от " + comment.getOwner(),
                        comment.getOwner().getDisplayName(),
                        convertEpochToLocalDateTime(comment.getCreationDate()),
                        comment.getBody(),
                        link.getChat().getId())));
    }

    private Optional<LocalDateTime> checkStackOverflow(Link link) {
        return extractQuestionId(link.getUrl())
                .flatMap(this::fetchStackOverflowQuestion)
                .flatMap(response -> processStackOverflowResponse(link, response));
    }

    private boolean isGitHubLink(String url) {
        return url.contains("github.com");
    }

    private boolean isStackOverflowLink(String url) {
        return url.contains("stackoverflow.com");
    }

    private void logUnsupportedLink(String url) {
        log.warn("Неподдерживаемый тип ссылки: {}", url);
    }

    private Optional<String[]> extractGitHubOwnerAndRepo(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(new String[] {matcher.group(1), matcher.group(2)});
    }

    private Optional<GitHubResponse> fetchGitHubRepository(String owner, String repo) {
        return gitHabClient.fetchRepository(owner, repo);
    }

    private Optional<LocalDateTime> processGitHubResponse(Link link, GitHubResponse response) {
        LocalDateTime updatedAt = parseGitHubDate(response.getUpdatedAt());

        if (isNewerThanLastUpdate(updatedAt, link.getLastUpdated())) {
            logUpdateFound(link.getUrl(), link.getLastUpdated(), updatedAt);
            return Optional.of(updatedAt);
        }
        return Optional.empty();
    }

    private LocalDateTime parseGitHubDate(String date) {
        return LocalDateTime.parse(date.replace("Z", ""), GITHUB_DATE_FORMATTER);
    }

    private Optional<Long> extractQuestionId(String url) {
        Matcher matcher = STACKOVERFLOW_PATTERN.matcher(url);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(Long.parseLong(matcher.group(1)));
    }

    private Optional<StackOverflowResponse> fetchStackOverflowQuestion(Long questionId) {
        return stackOverflowClient.fetchQuestion(questionId);
    }

    private Optional<LocalDateTime> processStackOverflowResponse(Link link, StackOverflowResponse response) {
        return extractFirstItem(response)
                .map(this::convertToLocalDateTime)
                .filter(updatedAt -> isNewerThanLastUpdate(updatedAt, link.getLastUpdated()))
                .map(updatedAt -> {
                    logUpdateFound(link.getUrl(), link.getLastUpdated(), updatedAt);
                    return updatedAt;
                });
    }

    private Optional<Item> extractFirstItem(StackOverflowResponse response) {
        if (response.getItems() == null || response.getItems().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(response.getItems().get(0));
    }

    private LocalDateTime convertToLocalDateTime(Item item) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(item.getLastActivityDate()), ZoneId.systemDefault());
    }

    private boolean isNewerThanLastUpdate(LocalDateTime newDate, LocalDateTime lastUpdate) {
        return newDate != null && newDate.isAfter(lastUpdate);
    }

    private void logUpdateFound(String url, LocalDateTime oldDate, LocalDateTime newDate) {
        log.atInfo()
                .addKeyValue("url", url)
                .addKeyValue("oldDate", oldDate)
                .addKeyValue("newDate", newDate)
                .log("Обнаружено обновление");
    }

    private LocalDateTime convertEpochToLocalDateTime(Long epochSeconds) {
        if (epochSeconds == null) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneId.systemDefault());
    }
}
