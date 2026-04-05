package backend.academy.linktracker.scrapper.properties;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.github")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Component
public class GithubProperties {

    @NotEmpty
    private String token;

    @PostConstruct
    public void check(){
        System.out.println("ENV exists = " + (System.getenv("GITHUB_TOKEN") != null));
        System.out.println("TOKEN exists = " + (token != null && !token.isEmpty()));
    }
}
