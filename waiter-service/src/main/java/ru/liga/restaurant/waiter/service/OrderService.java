package ru.liga.restaurant.waiter.service;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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
import ru.liga.restaurant.waiter.entity.WaiterAccount;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterAccountRepository;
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
    private final WaiterAccountRepository waiterAccountRepository;

    /**
     * Возвращает страницу заказов.
     */
    @Transactional(readOnly = true)
    public PageResponseDto<WaiterOrderResponseDto> getAll(int page, int size) {
        validatePage(page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<WaiterOrder> results = waiterOrderRepository.findAll(pageable);
        return toPage(results);

    }

    /**
     * Возвращает заказ по ID.
     */
    @Transactional(readOnly = true)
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
    @Transactional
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
    @Transactional(readOnly = true)
    public PageResponseDto<WaiterOrderResponseDto> getByStatus(OrderStatus status, int page, int size) {
        validatePage(page, size);
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").ascending());

        Page<WaiterOrder> results = waiterOrderRepository.findByStatus(status, pageable);
        return toPage(results);

    }

    private void validatePage(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Номер страницы не может быть отрицательным, "
                                               + "а размер страницы должен быть больше нуля"
            );
        }
    }

    private PageResponseDto<WaiterOrderResponseDto> toPage(Page<WaiterOrder> orders) {
        List<Long> orderIds = orders.getContent().stream()
                .map(WaiterOrder::getId)
                .toList();

        Map<Long, List<OrderPosition>> positionsByOrderId = new HashMap<>();

        if (!orderIds.isEmpty()) {
            for (OrderPosition position : orderPositionRepository.findByOrderIdIn(orderIds)) {
                positionsByOrderId.computeIfAbsent(position.getOrder().getId(), id -> new ArrayList<>())
                        .add(position);
            }
        }

        List<WaiterOrderResponseDto> content = orders.getContent().stream()
                .map(order -> waiterOrderMapper.toDto(
                        order,
                        positionsByOrderId.getOrDefault(order.getId(), List.of())
                ))
                .toList();

        return new PageResponseDto<>(
                content,
                orders.getNumber(),
                orders.getSize(),
                orders.getTotalElements(),
                orders.getTotalPages()
        );
    }

    /**
     * Проверяет заказ на кухне и сохраняет его вместе с позициями.
     */
    @Transactional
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

        WaiterAccount waiter = waiterAccountRepository.findById(request.waiterId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Официант с id = " + request.waiterId() + " не найден"
                ));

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
        order.setWaiter(waiter);
        order.setStatus(OrderStatus.NEW);
        order.setCreateDttm(OffsetDateTime.now());

        WaiterOrder savedOrder = waiterOrderRepository.save(order);

        List<OrderPosition> positions = request.positions().stream()
                .map(dto -> {
                    OrderPosition position = orderPositionMapper.toEntity(dto);
                    position.setMenu(menusById.get(dto.menuPositionId()));
                    position.setOrder(savedOrder);
                    return position;
                })
                .toList();

        List<OrderPosition> savedPositions = orderPositionRepository.saveAll(positions);
        incrementOrderCounterAfterCommit();
        log.info("Заказ создан: orderId={}, waiterId={}", savedOrder.getId(), savedOrder.getWaiter().getId());
        return waiterOrderMapper.toDto(savedOrder, savedPositions);
    }

    private void incrementOrderCounterAfterCommit() {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        meterRegistry.counter("restaurant.orders.successful").increment();
                    }
                }
        );
    }
}
