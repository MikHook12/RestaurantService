package ru.liga.restaurant.waiter.exception;

/**
 * Исключение, возникающее при отсутствии позиции меню
 * с указанным идентификатором.
 */
public class MenuNotFoundException extends RuntimeException {

    public MenuNotFoundException(Long id) {
        super("Позиция меню с id " + id + " не найдена");
    }
}
