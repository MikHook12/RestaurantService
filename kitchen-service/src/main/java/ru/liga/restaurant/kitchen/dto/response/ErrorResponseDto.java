package ru.liga.restaurant.kitchen.dto.response;

public record ErrorResponseDto(
        int status,
        String message
) {
}
