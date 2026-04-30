package backend.academy.linktracker.scrapper.perfomance;

import backend.academy.linktracker.scrapper.services.cache.CachedLinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
class PerformanceTest {

    @Container
    static GenericContainer<?> valkey = new GenericContainer<>(DockerImageName.parse("valkey/valkey:latest"))
        .withExposedPorts(6379);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.cluster.nodes",
            () -> valkey.getHost() + ":" + valkey.getMappedPort(6379));
        registry.add("spring.data.redis.cluster.ttl-minutes", () -> 10);
    }

    @Autowired
    private CachedLinkService cachedLinkService;

    @Test
    void runPerformanceComparison() throws IOException {
        Long chatId = 777L;
        int iterations = 1000;
        try {
            cachedLinkService.getLinks(chatId, null, 0, 10);
            Thread.sleep(1000);
        } catch (Exception ignored) {}
        long startCold = System.nanoTime();
        cachedLinkService.getLinks(chatId, "new-tag", 0, 10);
        long endCold = System.nanoTime() - startCold;
        long totalHotTime = 0;
        for (int i = 0; i < iterations; i++) {
            long start = System.nanoTime();
            cachedLinkService.getLinks(chatId, "new-tag", 0, 10);
            totalHotTime += (System.nanoTime() - start);
        }
        double avgHotTime = (double) totalHotTime / iterations;
        double coldMs = endCold / 1_000_000.0;
        double hotMs = avgHotTime / 1_000_000.0;
        double speedup = (double) endCold / avgHotTime;
        generateReport(coldMs, hotMs, speedup, iterations);
    }

    private void generateReport(double coldMs, double hotMs, double speedup, int iterations) throws IOException {
        Path reportDir = Paths.get("report");
        if (!Files.exists(reportDir)) {
            Files.createDirectories(reportDir);
        }
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = String.format("performance_report_%s.txt", timestamp);
        Path reportFile = reportDir.resolve(filename);
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(60)).append("\n");
        report.append("ОТЧЕТ О ПРОИЗВОДИТЕЛЬНОСТИ CACHEDLINK SERVICE\n");
        report.append("=".repeat(60)).append("\n\n");
        report.append("Дата и время теста: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        report.append("Количество итераций (hot start): ").append(iterations).append("\n\n");
        report.append("-".repeat(60)).append("\n");
        report.append("РЕЗУЛЬТАТЫ ЗАМЕРОВ:\n");
        report.append("-".repeat(60)).append("\n");
        report.append(String.format("Без кэша (cold start): %10.3f ms\n", coldMs));
        report.append(String.format("С CSC кэшем (hot start): %10.3f ms (среднее)\n", hotMs));
        report.append(String.format("Ускорение: %30.1f x\n", speedup));
        report.append("\n").append("-".repeat(60)).append("\n");
        report.append("ДЕТАЛИ ТЕСТА:\n");
        report.append("-".repeat(60)).append("\n");
        report.append(String.format("Время без кэша (наносекунды): %d ns\n", (long)(coldMs * 1_000_000)));
        report.append(String.format("Время с кэшем (наносекунды): %.0f ns (среднее)\n", hotMs * 1_000_000));
        report.append(String.format("Экономия времени: %.1f%%\n", (1 - 1/speedup) * 100));
        report.append("\n").append("-".repeat(60)).append("\n");
        report.append("КОНФИГУРАЦИЯ:\n");
        report.append("-".repeat(60)).append("\n");
        report.append("Valkey контейнер: valkey/valkey:latest\n");
        report.append("Метод тестирования: CachedLinkService.getLinks()\n");
        report.append("\n").append("=".repeat(60)).append("\n");
        report.append("КОНЕЦ ОТЧЕТА\n");
        report.append("=".repeat(60)).append("\n");
        Files.writeString(reportFile, report.toString());
        System.out.println("\nОтчет сохранен: " + reportFile.toAbsolutePath());
    }
}
