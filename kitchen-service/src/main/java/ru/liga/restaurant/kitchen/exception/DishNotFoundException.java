package ru.liga.restaurant.kitchen.exception;

public class DishNotFoundException extends RuntimeException {

    public DishNotFoundException(Long id) {
        super("Позиция блюда с id " + id + " не найдена");
    }
}