package ru.liga.restaurant.waiter.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WaiterOrderMapper {

    private final OrderPositionMapper orderPositionMapper;

    public WaiterOrder toEntity(WaiterOrderRequestDto dto) {
        return new WaiterOrder(
                null,
                OrderStatus.NEW,
                OffsetDateTime.now(),
                dto.waiterId(),
                dto.tableNo()
        );
    }

    public WaiterOrderResponseDto toDto(WaiterOrder order, List<OrderPosition> positions) {
        return new WaiterOrderResponseDto(
                order.getId(),
                order.getStatus(),
                order.getCreateDttm(),
                order.getWaiterId(),
                order.getTableNo(),
                positions.stream()
                        .map(orderPositionMapper::toDto)
                        .toList());
    }

    public OrderStatusResponseDto toStatusDto(WaiterOrder order) {
        return new OrderStatusResponseDto(order.getId(), order.getStatus());
    }
}
