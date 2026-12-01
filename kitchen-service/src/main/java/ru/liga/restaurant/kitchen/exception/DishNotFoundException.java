package ru.liga.restaurant.kitchen.exception;

/**
 * Ошибка при отсутствии блюда.
 */
public class DishNotFoundException extends RuntimeException {

    public DishNotFoundException(Long id) {
        super("Позиция блюда с id " + id + " не найдена");
    }
}
