package com.portfolio.inventory_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryManagementOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Management System API")
                        .description(
                            "REST APIs for managing products, categories, suppliers, " +
                            "purchase orders, and stock receiving."
                        )
                        .version("1.0.0"));
    }
}
