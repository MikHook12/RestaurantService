package ru.liga.restaurant.waiter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.service.MenuService;

/**
 * Запросы для работы с меню.
 */
@Tag(name = "Меню")
@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
public class MenuRestController {

    private final MenuService service;

    @Operation(summary = "Получить позицию меню")
    @GetMapping("/{id}")
    public MenuResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Создать позицию меню")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuResponseDto create(@RequestBody @Valid MenuRequestDto request) {
        return service.create(request);
    }

    @Operation(summary = "Изменить позицию меню")
    @PutMapping("/{id}")
    public MenuResponseDto update(@PathVariable Long id, @RequestBody @Valid MenuRequestDto request) {
        return service.update(id, request);
    }

    @Operation(summary = "Удалить позицию меню")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Operation(summary = "Получить меню с пагинацией")
    @GetMapping
    public PageResponseDto<MenuResponseDto> get(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAll(page, size);
    }
}
