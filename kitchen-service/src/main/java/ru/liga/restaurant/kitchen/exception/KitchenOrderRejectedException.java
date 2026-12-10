package ru.liga.restaurant.kitchen.exception;

/**
 * Бизнес-отказ кухни принять заказ.
 */
public class KitchenOrderRejectedException extends RuntimeException {

    public KitchenOrderRejectedException(String message) {
        super(message);
    }
}
