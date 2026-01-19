package com.ps.java_samples.integration;

import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
@Configuration
@Slf4j
public class RestClientConfig {
    private final ObservationRegistry observationRegistry;
    private final String taskApiUrl;

    public RestClientConfig(ObservationRegistry observationRegistry,
                            @Value("${task-api.url}") String taskApiUrl) {
        this.observationRegistry = observationRegistry;
        this.taskApiUrl = taskApiUrl;
    }

    @Bean
    public RestClient restClient( ) {

        return RestClient.
                builder().
                baseUrl(taskApiUrl).
                observationRegistry(observationRegistry).
                requestInterceptor((request, body, execution) -> {
                    request.getHeaders().forEach((k, v) -> log.info(k + " : " + v));
                    return execution.execute(request, body);
                }).
                build();
    }
}
