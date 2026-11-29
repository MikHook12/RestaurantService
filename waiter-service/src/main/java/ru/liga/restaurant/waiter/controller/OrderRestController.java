package ru.liga.restaurant.waiter.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.service.OrderService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService service;

    @GetMapping
    public ResponseEntity<PageResponseDto<WaiterOrderResponseDto>> getAll(@RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(service.findAll(page, size));

    }

    @GetMapping("/{id}")
    public ResponseEntity<WaiterOrderResponseDto> getOrderById(@PathVariable Long id){

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<OrderStatusResponseDto> getOrderStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.findOrderStatus(id));
    }

    @PostMapping()
    public ResponseEntity<WaiterOrderResponseDto> createOrder(@RequestBody @Valid WaiterOrderRequestDto request) {
        WaiterOrderResponseDto response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/order/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderStatusResponseDto> updateOrderStatus(@PathVariable Long id,
                                                               @RequestBody @Valid UpdateOrderStatusRequestDto request){
        return ResponseEntity.ok(service.updateOrderStatus(id, request));
    }

    @GetMapping(params = "status")
    public ResponseEntity<PageResponseDto<WaiterOrderResponseDto>> getOrderWithStatus(
            @RequestParam OrderStatus status, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(service.findWithStatus(status, page, size));
    }
}
