package ru.liga.restaurant.waiter.dto.response;

public record OrderPositionResponseDto(
        Long id,
        Long menuPositionId,
        Long dishNum
) {
}
