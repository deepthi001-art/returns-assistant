package com.returnsassistant.orderservice.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description for the generated OpenAPI spec (served at /v3/api-docs). */
@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    @Bean
    OpenAPI orderServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Order service API")
                .version("v1")
                .description("Stand-in for the shop's existing order system (India, INR). "
                        + "Read-only. Every lookup is scoped to the customer's email."));
    }
}
