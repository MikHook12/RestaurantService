package ru.liga.restaurant.waiter.entity;

/**
 * Возможные статусы заказа.
 */
public enum OrderStatus {
    NEW,
    CONFIRMED,
    IN_PROGRESS,
    READY,
    COMPLETED,
    CANCELLED
}
