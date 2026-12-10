package ru.liga.restaurant.waiter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.service.order.KitchenOrderDispatchService;
import ru.liga.restaurant.waiter.service.order.OrderService;
import ru.liga.restaurant.waiter.service.order.OrderServiceFacade;

import java.util.concurrent.CompletableFuture;

/**
 * Запросы для работы с заказами.
 */
@Tag(name = "Заказы")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService service;
    private final OrderServiceFacade orderServiceFacade;
    private final KitchenOrderDispatchService kitchenOrderDispatchService;

    /**
     * Возвращает страницу заказов.
     */
    @Operation(summary = "Получить заказы с пагинацией")
    @GetMapping
    public PageResponseDto<WaiterOrderResponseDto> getAll(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return status == null
                ? service.getAll(page, size)
                : service.getByStatus(status, page, size);
    }

    /**
     * Возвращает заказ по ID.
     */
    @Operation(summary = "Получить заказ")
    @GetMapping("/{id}")
    public WaiterOrderResponseDto getOrderById(@PathVariable Long id) {
        return service.getById(id);
    }

    /**
     * Возвращает текущий статус заказа.
     */
    @Operation(summary = "Получить статус заказа")
    @GetMapping("/{id}/status")
    public OrderStatusResponseDto getOrderStatus(@PathVariable Long id) {
        return service.getOrderStatus(id);
    }

    /**
     * Создаёт заказ после проверки кухни.
     */
    @Operation(summary = "Создать заказ")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaiterOrderResponseDto createOrder(
            @RequestBody @Valid WaiterOrderRequestDto request) {
        return orderServiceFacade.create(request);
    }

    /**
     * Устанавливает новый статус заказа.
     */
    @Operation(summary = "Обновить статус заказа")
    @PutMapping("/{id}")
    public OrderStatusResponseDto updateOrderStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateOrderStatusRequestDto request) {
        return service.updateOrderStatus(id, request);
    }

    /**
     * Подтверждает сохранённый заказ и отправляет его на кухню.
     */
    @Operation(summary = "Подтвердить заказ и отправить на кухню")
    @PostMapping("/{id}/send-to-kitchen")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<Void> sendToKitchen(@PathVariable Long id) {
        return kitchenOrderDispatchService.send(id);
    }
}
