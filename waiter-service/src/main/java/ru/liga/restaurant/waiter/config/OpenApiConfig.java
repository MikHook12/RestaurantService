package ru.liga.restaurant.waiter.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Настройки описания API в Swagger.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Restaurant — сервис официантов",
        version = "1.0",
        description = "Меню и заказы. Перед созданием заказа кухня вызывается через Feign. Данные хранятся в памяти."
))
public class OpenApiConfig {
}
