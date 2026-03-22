package com.sunking.payg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder, @Value("${app.gateway.timeout-ms:5000}") int timeoutMs) {

        Duration timeout = Duration.ofMillis(timeoutMs);
        return builder.setConnectTimeout(timeout).setReadTimeout(timeout).build();
    }

}


