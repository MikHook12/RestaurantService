package ru.liga.restaurant.waiter.exception;

/**
 * Ошибка удаления позиции меню, которая используется в заказе.
 */
public class MenuInUseException extends RuntimeException {

    public MenuInUseException(Long id) {
        super("Нельзя удалить позицию меню с id " + id + ": она используется в заказах");
    }
}
