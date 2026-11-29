package ru.liga.restaurant.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.kitchen.service.DishService;

import java.net.URI;

@Tag(name = "Блюда кухни")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dishes")
public class DishRestController {

    private final DishService service;


    @Operation(summary = "Добавить блюдо")
    @PostMapping
    public ResponseEntity<DishResponseDto> create(@RequestBody @Valid DishRequestDto request) {
        DishResponseDto response = service.createDish(request);
        return ResponseEntity.created(URI.create("/api/v1/dishes/" + response.id())).body(response);

    }

    @Operation(summary = "Получить информацию о блюде")
    @GetMapping("/{id}")
    public ResponseEntity<DishResponseDto> getDishInfo(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDishInfo(id));
    }


    @Operation(summary = "Проверить возможность приготовления заказа")
    @PostMapping("/check")
    public ResponseEntity<KitchenCheckResponseDto> checkOrder(@Valid @RequestBody KitchenCheckRequestDto request) {

        return ResponseEntity.ok(service.checkOrder(request));
    }

    @Operation(summary = "Изменить информацию о блюде")
    @PutMapping("/{id}")
    public ResponseEntity<DishResponseDto> update(@RequestBody @Valid DishUpdateRequestDto request, @PathVariable Long id) {
        return ResponseEntity.ok(service.updateDishInfo(id, request));
    }

    @Operation(summary = "Удалить блюдо")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }


}
