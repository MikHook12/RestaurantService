package ru.liga.restaurant.kitchen.dto.response;

/**
 * Идентификатор и текущий статус заказа кухни.
 *
 * @param orderId идентификатор заказа кухни
 * @param status статус заказа
 */
public record KitchenOrderStatusResponseDto(Long orderId, String status) {
}
