package backend.academy.linktracker.ai.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;
import java.util.List;


@Validated
@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppConfig {
    @NotNull
    private Filtering filtering = new Filtering();

    @NotNull
    private Summarization summarization = new Summarization();

    @NotNull
    private Prioritization prioritization = new Prioritization();

    @NotNull
    private Grouping grouping = new Grouping();

    @Getter
    @Setter
    public static class Filtering {
        @NotEmpty
        private List<String> stopWords;
        @NotEmpty
        private List<String> excludedAuthors;
        @Min(0)
        private Integer minLength;
    }

    @Getter
    @Setter
    public static class Summarization {
        @Min(1)
        private Integer threshold;
    }

    @Getter
    @Setter
    public static class Prioritization {
        @NotEmpty
        private List<String> highKeywords;

        @NotEmpty
        private List<String> lowKeywords;
    }

    @Getter
    @Setter
    public static class Grouping {
        @Min(1)
        private Long windowMs;
    }
}
