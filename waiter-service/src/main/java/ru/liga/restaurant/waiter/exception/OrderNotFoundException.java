package ru.liga.restaurant.waiter.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Заказ с id " + id + " не найден");
    }
}
