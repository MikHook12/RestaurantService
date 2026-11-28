package ru.liga.restaurant.waiter.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final WaiterOrderMapper waiterOrderMapper;
    private final OrderPositionMapper orderPositionMapper;

    private final OrderPositionRepository orderPositionRepository;
    private final WaiterOrderRepository waiterOrderRepository;
    private final MenuRepository menuRepository;

    public PageResponseDto<WaiterOrderResponseDto> findAll(int page, int size) {
        return toPage(waiterOrderRepository.findAll(), page, size);
    }

    public WaiterOrderResponseDto findById(Long id) {
        return waiterOrderRepository.findById(id)
                .map(order -> waiterOrderMapper.toDto(
                        order,
                        orderPositionRepository.findByOrderId(order.getId())))
                .orElseThrow(() -> new OrderNotFoundException(id));

    }

    public OrderStatusResponseDto findOrderStatus(Long id) {
        return waiterOrderMapper.toStatusDto(getOrder(id));
    }

    public OrderStatusResponseDto updateOrderStatus(Long id, UpdateOrderStatusRequestDto statusUpdate) {
        WaiterOrder order = getOrder(id);
        order.setStatus(statusUpdate.status());
        waiterOrderRepository.save(order);
        return waiterOrderMapper.toStatusDto(order);
    }

    private WaiterOrder getOrder(Long id) {
        return waiterOrderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public PageResponseDto<WaiterOrderResponseDto> findWithStatus(
            OrderStatus status, int page, int size) {

        List<WaiterOrder> orders = waiterOrderRepository.findAll().stream()
                .filter(order -> order.getStatus() == status)
                .toList();
        return toPage(orders, page, size);
    }

    private PageResponseDto<WaiterOrderResponseDto> toPage(List<WaiterOrder> orders, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException(
                    "Номер страницы не может быть отрицательным, " +
                    "а размер страницы должен быть больше нуля"
            );
        }

        int totalElements = orders.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        long offset = (long) page * size;

        List<WaiterOrderResponseDto> content = orders.stream()
                .skip(offset)
                .limit(size)
                .map(order -> waiterOrderMapper.toDto(
                        order,
                        orderPositionRepository.findByOrderId(order.getId())
                ))
                .toList();

        return new PageResponseDto<>(
                content,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    public WaiterOrderResponseDto create(WaiterOrderRequestDto request) {

        for (var position : request.positions()) {
            if (!menuRepository.existsById(position.menuPositionId())) {
                throw new MenuNotFoundException(position.menuPositionId());
            }
        }

        WaiterOrder order = waiterOrderMapper.toEntity(request);

        WaiterOrder savedOrder = waiterOrderRepository.save(order);

        List<OrderPosition> positions = request.positions().stream()
                .map(position -> orderPositionMapper.toEntity(
                        position,
                        savedOrder.getId()
                ))
                .map(orderPositionRepository::save)
                .toList();

        return waiterOrderMapper.toDto(savedOrder, positions);
    }


}
