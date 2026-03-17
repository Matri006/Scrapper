package backend.academy.linktracker.scrapper.configurations;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {
    @Bean
    public RestClient gitHubRestClient(GithubProperties githubProperties) {
        return RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + githubProperties.getToken())
                .build();
    }

    @Bean
    public RestClient stackOverFlowRestClient(StackoverflowProperties stackoverflowProperties) {
        return RestClient.builder()
                .baseUrl("https://api.stackexchange.com/2.3")
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
    }
}
