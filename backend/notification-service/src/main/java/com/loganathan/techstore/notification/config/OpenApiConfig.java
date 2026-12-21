package com.loganathan.techstore.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("TechStore Notification Service API")
                .version("v1")
                .description("Phase 2 notification service for the TechStore learning portfolio. Demo data and test payments only."));
    }
}
