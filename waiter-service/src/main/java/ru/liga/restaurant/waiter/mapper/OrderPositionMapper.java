package ru.liga.restaurant.waiter.mapper;

import org.springframework.stereotype.Component;
import ru.liga.restaurant.waiter.dto.request.OrderPositionRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderPositionResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;

@Component
public class OrderPositionMapper {

    public OrderPosition toEntity(OrderPositionRequestDto dto, Long orderId) {
        return new OrderPosition(
                null,
                dto.dishNum(),
                dto.menuPositionId(),
                orderId);
    }

    public OrderPositionResponseDto toDto(OrderPosition position) {
        return new OrderPositionResponseDto(
                position.getId(),
                position.getMenuPositionId(),
                position.getDishNum());
    }


}
