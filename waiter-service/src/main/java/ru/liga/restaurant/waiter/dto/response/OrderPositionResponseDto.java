package ru.liga.restaurant.waiter.dto.response;

/**
 * Данные сохранённой позиции заказа.
 *
 * @param dishNum количество порций
 * @param id идентификатор записи
 * @param menuPositionId идентификатор позиции меню
 */
public record OrderPositionResponseDto(
        Long id,
        Long menuPositionId,
        Long dishNum
) {
}
