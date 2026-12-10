package ru.liga.restaurant.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.liga.restaurant.kitchen.dto.response.KitchenOrderStatusResponseDto;
import ru.liga.restaurant.kitchen.service.KitchenOrderService;

import java.util.concurrent.CompletableFuture;

/**
 * Запросы для работы с заказами кухни.
 */
@Tag(name = "Заказы кухни")
@RestController
@RequestMapping("/api/v1/kitchen-orders")
@RequiredArgsConstructor
public class KitchenOrderRestController {

    private final KitchenOrderService service;

    /**
     * Переводит новый заказ кухни в работу.
     */
    @Operation(summary = "Взять заказ кухни в работу")
    @PostMapping("/{id}/start")
    public KitchenOrderStatusResponseDto start(@PathVariable Long id) {
        return service.start(id);
    }

    /**
     * Завершает приготовление заказа и отправляет сообщение официанту.
     */
    @Operation(summary = "Завершить заказ кухни и сообщить о готовности")
    @PostMapping("/{id}/complete")
    public CompletableFuture<KitchenOrderStatusResponseDto> complete(@PathVariable Long id) {
        return service.complete(id);
    }
}
