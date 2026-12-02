package ru.liga.restaurant.waiter.service;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.client.KitchenClient;
import ru.liga.restaurant.waiter.dto.request.DishCheckRequestDto;
import ru.liga.restaurant.waiter.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.waiter.dto.request.OrderPositionRequestDto;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Работа с заказами и проверка возможности их приготовления.
 */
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
    private final MeterRegistry meterRegistry;

    /**
     * Возвращает страницу заказов.
     */
    public PageResponseDto<WaiterOrderResponseDto> getAll(int page, int size) {
        validatePage(page, size);
        return toPage(waiterOrderRepository.findAll(page, size),
                waiterOrderRepository.count(), page, size);
    }

    /**
     * Возвращает заказ по ID.
     */
    public WaiterOrderResponseDto getById(Long id) {
        log.debug("Ищем заказ с id = {}", id);
        return waiterOrderRepository.findById(id)
                .map(order -> waiterOrderMapper.toDto(
                        order,
                        orderPositionRepository.findByOrderId(order.getId())))
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    /**
     * Возвращает текущий статус заказа.
     */
    public OrderStatusResponseDto getOrderStatus(Long id) {
        return waiterOrderMapper.toStatusDto(getOrder(id));
    }

    /**
     * Устанавливает новый статус заказа.
     */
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

    /**
     * Возвращает страницу заказов с указанным статусом.
     */
    public PageResponseDto<WaiterOrderResponseDto> getByStatus(
            OrderStatus status, int page, int size) {
        validatePage(page, size);
        return toPage(waiterOrderRepository.findByStatus(status, page, size),
                waiterOrderRepository.countByStatus(status), page, size);
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException(
                    "Номер страницы не может быть отрицательным, "
                    + "а размер страницы должен быть больше нуля"
            );
        }
    }

    private PageResponseDto<WaiterOrderResponseDto> toPage(
            List<WaiterOrder> orders, long totalElements, int page, int size) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        List<Long> orderIds = orders.stream()
                .map(WaiterOrder::getId)
                .toList();
        Map<Long, List<OrderPosition>> positionsByOrderId = new HashMap<>();
        for (OrderPosition position : orderPositionRepository.findByOrderIdIn(orderIds)) {
            positionsByOrderId.computeIfAbsent(position.getOrderId(), id -> new ArrayList<>())
                    .add(position);
        }
        List<WaiterOrderResponseDto> content = orders.stream()
                .map(order -> waiterOrderMapper.toDto(
                        order,
                        positionsByOrderId.getOrDefault(order.getId(), List.of())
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

    /**
     * Проверяет заказ на кухне и сохраняет его вместе с позициями.
     */
    public WaiterOrderResponseDto create(WaiterOrderRequestDto request) {
        log.info("Начато создание заказа, waiterId = {}", request.waiterId());
        List<Long> menuIds = request.positions().stream()
                .map(OrderPositionRequestDto::menuPositionId)
                .distinct()
                .toList();
        Map<Long, Menu> menusById = new HashMap<>();
        for (Menu menu : menuRepository.findAllById(menuIds)) {
            menusById.put(menu.getId(), menu);
        }

        List<DishCheckRequestDto> kitchenPositions = new ArrayList<>();
        for (OrderPositionRequestDto position : request.positions()) {
            Menu menu = menusById.get(position.menuPositionId());
            if (menu == null) {
                throw new MenuNotFoundException(position.menuPositionId());
            }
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
        List<OrderPosition> positions = request.positions().stream()
                .map(position -> orderPositionMapper.toEntity(position, savedOrder.getId()))
                .toList();
        List<OrderPosition> savedPositions = orderPositionRepository.saveAll(positions);
        meterRegistry.counter("restaurant.orders.successful").increment();

        log.info("Заказ создан: orderId={}, waiterId={}", savedOrder.getId(), savedOrder.getWaiterId());
        return waiterOrderMapper.toDto(savedOrder, savedPositions);
    }
}
