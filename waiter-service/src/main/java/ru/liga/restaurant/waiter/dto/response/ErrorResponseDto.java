package ru.liga.restaurant.waiter.dto.response;

public record ErrorResponseDto(
        int status,
        String message
) {
}
