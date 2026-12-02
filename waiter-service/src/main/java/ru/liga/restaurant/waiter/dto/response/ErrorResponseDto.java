package ru.liga.restaurant.waiter.dto.response;

/**
 * Код и описание ошибки.
 */
public record ErrorResponseDto(
        int status,
        String message
) {
}
