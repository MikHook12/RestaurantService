package ru.liga.restaurant.waiter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.service.MenuService;

import java.net.URI;

@Tag(name = "Меню")
@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
public class MenuRestController {

    private final MenuService service;

    @Operation(summary = "Получить позицию меню")
    @GetMapping("/{id}")
    public ResponseEntity<MenuResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Создать позицию меню")
    @PostMapping
    public ResponseEntity<MenuResponseDto> create(@RequestBody @Valid MenuRequestDto request) {
        MenuResponseDto response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/menu/" + response.id())).body(response);
    }


    @Operation(summary = "Изменить позицию меню")
    @PutMapping("/{id}")
    public ResponseEntity<MenuResponseDto> update(@PathVariable Long id, @RequestBody @Valid MenuRequestDto request){
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "Удалить позицию меню")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Получить меню с пагинацией")
    @GetMapping
    public ResponseEntity<PageResponseDto<MenuResponseDto>> get(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.findAll(page, size));
    }
}
