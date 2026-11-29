package ru.liga.restaurant.kitchen.controller;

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

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dishes")
public class DishRestController {

    private final DishService service;


    @PostMapping
    public ResponseEntity<DishResponseDto> create(@RequestBody @Valid DishRequestDto request) {
        DishResponseDto response = service.createDish(request);
        return ResponseEntity.created(URI.create("/api/v1/dishes/" + response.id())).body(response);

    }

    @GetMapping("/{id}")
    public ResponseEntity<DishResponseDto> getDishInfo(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDishInfo(id));
    }


    @PostMapping("/check")
    public ResponseEntity<KitchenCheckResponseDto> checkOrder(@Valid @RequestBody KitchenCheckRequestDto request) {

        return ResponseEntity.ok(service.checkOrder(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DishResponseDto> update(@RequestBody @Valid DishUpdateRequestDto request, @PathVariable Long id) {
        return ResponseEntity.ok(service.updateDishInfo(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }


}
