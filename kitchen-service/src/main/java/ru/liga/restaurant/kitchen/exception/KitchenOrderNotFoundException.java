package ru.liga.restaurant.kitchen.exception;

/**
 * Ошибка при отсутствии заказа кухни.
 */
public class KitchenOrderNotFoundException extends RuntimeException {

    public KitchenOrderNotFoundException(Long id) {
        super("Заказ кухни с id " + id + " не найден");
    }
}
