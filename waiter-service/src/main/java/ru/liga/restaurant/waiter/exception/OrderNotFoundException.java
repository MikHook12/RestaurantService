package ru.liga.restaurant.waiter.exception;

/**
 * Ошибка при отсутствии заказа.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Заказ с id " + id + " не найден");
    }
}
