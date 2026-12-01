package ru.liga.restaurant.waiter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.service.OrderService;

/**
 * Запросы для работы с заказами.
 */
@Tag(name = "Заказы")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService service;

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

    @Operation(summary = "Получить заказ")
    @GetMapping("/{id}")
    public WaiterOrderResponseDto getOrderById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Получить статус заказа")
    @GetMapping("/{id}/status")
    public OrderStatusResponseDto getOrderStatus(@PathVariable Long id) {
        return service.getOrderStatus(id);
    }

    @Operation(summary = "Создать заказ")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaiterOrderResponseDto createOrder(@RequestBody @Valid WaiterOrderRequestDto request) {
        return service.create(request);
    }

    @Operation(summary = "Обновить статус заказа")
    @PutMapping("/{id}")
    public OrderStatusResponseDto updateOrderStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateOrderStatusRequestDto request) {
        return service.updateOrderStatus(id, request);
    }
}
