package com.maybank.cardsit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exposes a Swagger UI at /swagger-ui.html so the API can also be
 * explored in-browser in addition to the provided Postman collection.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cardsItOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cards IT - Java Backend Assignment API")
                        .version("1.0.0")
                        .description("Delivery & Ops CFS & Core Banking - Cards IT Java Backend Interview Assignment"));
    }
}
