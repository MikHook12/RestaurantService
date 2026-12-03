package ru.liga.restaurant.kitchen.dto.response;

/**
 * Код и описание ошибки.
 *
 * @param message описание ошибки
 * @param status статус
 */
public record ErrorResponseDto(
        int status,
        String message
) {
}
