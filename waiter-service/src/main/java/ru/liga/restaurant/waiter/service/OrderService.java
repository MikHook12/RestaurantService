package ru.liga.restaurant.waiter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.client.KitchenClient;
import ru.liga.restaurant.waiter.dto.request.*;
import ru.liga.restaurant.waiter.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final WaiterOrderMapper waiterOrderMapper;
    private final OrderPositionMapper orderPositionMapper;

    private final OrderPositionRepository orderPositionRepository;
    private final WaiterOrderRepository waiterOrderRepository;
    private final MenuRepository menuRepository;
    private final KitchenClient kitchenClient;

    public PageResponseDto<WaiterOrderResponseDto> findAll(int page, int size) {
        return toPage(waiterOrderRepository.findAll(), page, size);
    }

    public WaiterOrderResponseDto findById(Long id) {
        log.debug("Ищем заказ с id = {}", id);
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
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(statusUpdate.status());
        waiterOrderRepository.save(order);
        log.info("Изменен статус заказа: orderId={}, oldStatus={}, newStatus={}", id, oldStatus, order.getStatus());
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
        log.info("Начато создание заказа, waiterId = {}", request.waiterId());

        List<DishCheckRequestDto> kitchenPositions = new ArrayList<>();
        for (OrderPositionRequestDto position : request.positions()) {
            Menu menu = menuRepository.findById(position.menuPositionId())
                    .orElseThrow(() -> new MenuNotFoundException(position.menuPositionId()));
            kitchenPositions.add(new DishCheckRequestDto(menu.getDishName(), position.dishNum()));
        }

        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(kitchenPositions);
        KitchenCheckResponseDto kitchenResponse = kitchenClient.checkOrder(kitchenRequest);
        log.debug("Результат проверки заказа в kitchen-service: waiterId={}, canPrepare={}",
                request.waiterId(), kitchenResponse.canPrepare());
        if (!kitchenResponse.canPrepare()) {
            log.warn("Кухня отклонила заказ, waiterId = {}", request.waiterId());
            throw new IllegalArgumentException("Кухня не может приготовить заказ");
        }

        WaiterOrder order = waiterOrderMapper.toEntity(request);
        order.setStatus(OrderStatus.NEW);
        order.setCreateDttm(OffsetDateTime.now());
        WaiterOrder savedOrder = waiterOrderRepository.save(order);
        List<OrderPosition> savedPositions = new ArrayList<>();
        for (OrderPositionRequestDto position : request.positions()) {
            OrderPosition orderPosition = orderPositionMapper.toEntity(position, savedOrder.getId());
            savedPositions.add(orderPositionRepository.save(orderPosition));
        }

        log.info("Заказ создан: orderId={}, waiterId={}", savedOrder.getId(), savedOrder.getWaiterId());
        return waiterOrderMapper.toDto(savedOrder, savedPositions);
    }
}
