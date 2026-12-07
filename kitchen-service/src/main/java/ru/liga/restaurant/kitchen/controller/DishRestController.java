package ru.liga.restaurant.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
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


    /**
     * Создаёт блюдо.
     */
    @Operation(summary = "Добавить блюдо")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishResponseDto create(@RequestBody @Valid DishRequestDto request) {
        return service.createDish(request);
    }

    /**
     * Возвращает информацию о блюде.
     */
    @Operation(summary = "Получить информацию о блюде")
    @GetMapping("/{id}")
    public DishResponseDto getDishInfo(@PathVariable Long id) {
        return service.getDishInfo(id);
    }

    /**
     * Проверяет, хватает ли порций для приготовления заказа.
     */
    @Operation(summary = "Проверить возможность приготовления заказа")
    @PostMapping("/check")
    public KitchenCheckResponseDto checkOrder(@Valid @RequestBody KitchenCheckRequestDto request) {
        return service.checkOrder(request);
    }

    /**
     * Обновляет данные блюда.
     */
    @Operation(summary = "Изменить информацию о блюде")
    @PutMapping("/{id}")
    public DishResponseDto update(@RequestBody @Valid DishUpdateRequestDto request, @PathVariable Long id) {
        return service.updateDishInfo(id, request);
    }

    /**
     * Удаляет блюдо по ID.
     */
    @Operation(summary = "Удалить блюдо")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    /**
     * Создаёт блюдо из XML-документа.
     */
    @Operation(summary = "Добавить блюдо из XML")
    @PostMapping(value = "/xml", consumes = MediaType.APPLICATION_XML_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DishResponseDto createFromXml(@RequestBody String xml) {
        return service.createDishFromXml(xml);
    }

    /**
     * Возвращает XML-документ блюда по ID.
     */
    @Operation(summary = "Получить блюдо в формате XML")
    @GetMapping(
            value = "/{id}/xml",
            produces = MediaType.APPLICATION_XML_VALUE
    )
    public String getDishXml(@PathVariable Long id) {
        return service.getDishXmlById(id);
    }
}
