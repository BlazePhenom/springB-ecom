package com.scaler.ecommerseApp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient() {
        // Base URL points to this same service for mock webhook callback
        return WebClient.builder()
                .baseUrl("http://localhost:8080")
                .build();
    }
}

