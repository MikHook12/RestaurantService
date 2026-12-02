package ru.liga.restaurant.kitchen.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Настройки описания API в Swagger.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Restaurant — сервис кухни",
        version = "1.0",
        description = "Информация о блюдах и проверка возможности приготовления заказа. "
                + "Проверка не уменьшает остатки. Данные хранятся в памяти."
))
public class OpenApiConfig {
}
