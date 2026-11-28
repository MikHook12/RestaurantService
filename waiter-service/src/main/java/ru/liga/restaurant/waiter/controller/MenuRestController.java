package ru.liga.restaurant.waiter.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.service.MenuService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
public class MenuRestController {

    private final MenuService service;

    @GetMapping("/{id}")
    public ResponseEntity<MenuResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<MenuResponseDto> create(@RequestBody @Valid MenuRequestDto request) {
        MenuResponseDto response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/menu/" + response.id())).body(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<MenuResponseDto> update(@PathVariable Long id, @RequestBody @Valid MenuRequestDto request){
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponseDto<MenuResponseDto>> get(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.findAll(page, size));
    }
}
