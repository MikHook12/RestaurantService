package ru.liga.restaurant.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.kitchen.service.DishService;

/**
 * Запросы для работы с блюдами кухни.
 */
@Tag(name = "Блюда кухни")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dishes")
public class DishRestController {

    private final DishService service;

    @Operation(summary = "Добавить блюдо")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishResponseDto create(@RequestBody @Valid DishRequestDto request) {
        return service.createDish(request);
    }

    @Operation(summary = "Получить информацию о блюде")
    @GetMapping("/{id}")
    public DishResponseDto getDishInfo(@PathVariable Long id) {
        return service.getDishInfo(id);
    }

    @Operation(summary = "Проверить возможность приготовления заказа")
    @PostMapping("/check")
    public KitchenCheckResponseDto checkOrder(@Valid @RequestBody KitchenCheckRequestDto request) {
        return service.checkOrder(request);
    }

    @Operation(summary = "Изменить информацию о блюде")
    @PutMapping("/{id}")
    public DishResponseDto update(@RequestBody @Valid DishUpdateRequestDto request, @PathVariable Long id) {
        return service.updateDishInfo(id, request);
    }

    @Operation(summary = "Удалить блюдо")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
