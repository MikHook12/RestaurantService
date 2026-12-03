package ru.liga.restaurant.waiter.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.WaiterOrder;

import java.util.List;

/**
 * Преобразование заказа и его позиций в DTO и обратно.
 */
@Mapper(componentModel = "spring", uses = OrderPositionMapper.class)
public interface WaiterOrderMapper {

    /**
     * Создаёт заказ. Статус и время создания задаются в сервисе.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createDttm", ignore = true)
    @Mapping(target = "waiter", ignore = true)
    WaiterOrder toEntity(WaiterOrderRequestDto dto);

    /**
     * Преобразует сущность в DTO для ответа.
     */
    @Mapping(target = "waiterId", source = "order.waiter.id")
    @Mapping(target = "positions", source = "positions")
    WaiterOrderResponseDto toDto(WaiterOrder order, List<OrderPosition> positions);

    /**
     * Преобразует идентификатор и статус заказа в DTO.
     */
    @Mapping(target = "orderId", source = "id")
    OrderStatusResponseDto toStatusDto(WaiterOrder order);
}
