package com.loganathan.techstore.customer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI customerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("TechStore Customer API")
                .version("v1")
                .description("Customer profiles and addresses for the TechStore learning portfolio"));
    }
}
