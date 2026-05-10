package backend.academy.linktracker.scrapper.configurations;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    @Value("${rest-client.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${rest-client.read-timeout:5000}")
    private int readTimeout;

    @Bean
    public RestClient gitHubRestClient(GithubProperties githubProperties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
            .requestFactory(factory)
            .baseUrl("https://api.github.com")
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + githubProperties.getToken())
            .build();
    }

    @Bean
    public RestClient stackOverFlowRestClient(StackoverflowProperties stackoverflowProperties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
            .requestFactory(factory)
            .baseUrl("https://api.stackexchange.com/2.3")
            .defaultHeader(HttpHeaders.ACCEPT, "application/json")
            .build();
    }

    @Bean
    public RestClient botRestClient(@Value("${app.bot.base-url:http://localhost:8080}") String botBaseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
            .requestFactory(factory)
            .baseUrl(botBaseUrl)
            .build();
    }
}
