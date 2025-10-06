package com.example.caching.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enable OpenAPI only if configured.
 */
@Configuration
public class SwaggerConfig {

    @Value("${app.swagger.enabled:true}")
    private boolean swaggerEnabled;

    @Bean
    public OpenAPI customOpenAPI() {
        if (!swaggerEnabled) {
            return new OpenAPI();
        }
        return new OpenAPI().info(new Info()
                .title("Caching Service API")
                .version("v1")
                .description("Simple caching service (LRU eviction to DB)"));
    }
}
