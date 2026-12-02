package ru.liga.restaurant.waiter.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.liga.restaurant.waiter.dto.request.OrderPositionRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderPositionResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;

/**
 * Преобразование позиции заказа в DTO и обратно.
 */
@Mapper(componentModel = "spring")
public interface OrderPositionMapper {

    /**
     * Создаёт позицию с идентификатором сохранённого заказа.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderId", source = "orderId")
    OrderPosition toEntity(OrderPositionRequestDto dto, Long orderId);

    /**
     * Преобразует сущность в DTO для ответа.
     */
    OrderPositionResponseDto toDto(OrderPosition position);
}
