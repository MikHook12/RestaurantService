package ru.liga.restaurant.waiter.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.WaiterOrder;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WaiterOrderMapper {

    private final OrderPositionMapper orderPositionMapper;

    public WaiterOrder toEntity(WaiterOrderRequestDto dto) {
        return new WaiterOrder(
                null,
                null,
                null,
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
