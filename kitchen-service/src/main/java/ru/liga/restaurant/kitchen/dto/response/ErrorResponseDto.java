package ru.liga.restaurant.kitchen.dto.response;

/**
 * Код и описание ошибки.
 */
public record ErrorResponseDto(
        int status,
        String message
) {
}
