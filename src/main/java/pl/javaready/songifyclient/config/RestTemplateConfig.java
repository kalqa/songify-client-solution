package pl.javaready.songifyclient.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
class RestTemplateConfig {

    @Bean
    RestTemplate songifyRestTemplate(RestTemplateBuilder builder,
                                     @Value("${songify.server.url}") String songifyUrl) {
        return builder
                .rootUri(songifyUrl)
                // Klient oparty o java.net.http.HttpClient. Stary HttpURLConnection
                // (SimpleClientHttpRequestFactory) rzuca "Invalid HTTP method: PATCH".
                .requestFactoryBuilder(ClientHttpRequestFactoryBuilder.jdk())
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(5))
                .build();
    }
}
