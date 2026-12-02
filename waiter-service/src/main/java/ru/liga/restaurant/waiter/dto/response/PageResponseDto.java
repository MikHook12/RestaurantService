package ru.liga.restaurant.waiter.dto.response;

import java.util.List;

/**
 * Страница данных с общим количеством записей и страниц.
 */
public record PageResponseDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
