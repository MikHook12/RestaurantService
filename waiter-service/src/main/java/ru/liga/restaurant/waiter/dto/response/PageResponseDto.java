package ru.liga.restaurant.waiter.dto.response;

import java.util.List;

/**
 * Страница данных с общим количеством записей и страниц.
 *
 * @param <T> тип данных страницы
 * @param content записи текущей страницы
 * @param page номер страницы, начиная с нуля
 * @param size размер страницы
 * @param totalElements общее количество записей
 * @param totalPages общее количество страниц
 */
public record PageResponseDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
