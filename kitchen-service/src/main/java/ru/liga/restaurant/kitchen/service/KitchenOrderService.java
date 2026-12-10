package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.kitchen.dto.response.KitchenOrderStatusResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;
import ru.liga.restaurant.kitchen.entity.KitchenOrder;
import ru.liga.restaurant.kitchen.entity.OrderToDish;
import ru.liga.restaurant.kitchen.exception.KitchenOrderNotFoundException;
import ru.liga.restaurant.kitchen.exception.KitchenOrderRejectedException;
import ru.liga.restaurant.kitchen.producer.KitchenOrderReadyProducer;
import ru.liga.restaurant.kitchen.repository.DishRepository;
import ru.liga.restaurant.kitchen.repository.KitchenOrderRepository;
import ru.liga.restaurant.kitchen.xml.order.OrderType;
import ru.liga.restaurant.kitchen.xml.order.PositionType;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Принятие заказов и управление приготовлением на стороне кухни.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderService {

    private final DishRepository dishRepository;
    private final KitchenOrderRepository kitchenOrderRepository;
    private final KitchenOrderReadyProducer kitchenOrderReadyProducer;

    /**
     * Проверяет и сохраняет заказ вместе с позициями.
     */
    @Transactional
    public void accept(OrderType request) {
        long orderNo = request.getOrderNo().longValueExact();
        if (orderNo <= 0) {
            throw new IllegalArgumentException("Номер заказа должен быть положительным");
        }

        Map<String, Long> quantities = collectQuantities(request);

        KitchenOrder order = new KitchenOrder(null, orderNo, "NEW", OffsetDateTime.now());

        if (kitchenOrderRepository.insertIfAbsent(order) == 0) {
            log.info("Заказ уже принят кухней: orderNo={}", orderNo);
            return;
        }

        Map<String, Dish> dishesByName = new HashMap<>();
        for (Dish dish : dishRepository.findByShortNameIn(quantities.keySet())) {
            dishesByName.putIfAbsent(dish.getShortName(), dish);
        }

        for (Map.Entry<String, Long> entry : quantities.entrySet()) {
            Dish dish = dishesByName.get(entry.getKey());

            if (dish == null) {
                throw new KitchenOrderRejectedException("Блюдо не найдено: " + entry.getKey());
            }

            if (dish.getBalance() < entry.getValue()) {
                throw new KitchenOrderRejectedException("Недостаточно порций блюда: " + entry.getKey());
            }

            OrderToDish position = new OrderToDish(order.getId(), dish.getId(), entry.getValue());
            kitchenOrderRepository.insertPosition(position);
        }

        log.info("Заказ принят кухней: orderNo={}, kitchenOrderId={}", orderNo, order.getId());
    }

    /**
     * Переводит новый заказ в работу по идентификатору кухни.
     */
    public KitchenOrderStatusResponseDto start(Long id) {
        if (kitchenOrderRepository.start(id) == 0) {
            if (kitchenOrderRepository.findById(id) == null) {
                throw new KitchenOrderNotFoundException(id);
            }
            throw new IllegalArgumentException("В работу можно взять только новый заказ кухни");
        }

        log.info("Заказ кухни взят в работу: kitchenOrderId={}", id);
        return new KitchenOrderStatusResponseDto(id, "IN_PROGRESS");
    }

    /**
     * Завершает приготовление и отправляет номер заказа официанту.
     */
    public CompletableFuture<KitchenOrderStatusResponseDto> complete(Long id) {
        KitchenOrder order = kitchenOrderRepository.findById(id);
        if (order == null) {
            throw new KitchenOrderNotFoundException(id);
        }
        if (kitchenOrderRepository.complete(id) == 0) {
            throw new IllegalArgumentException("Завершить можно только заказ кухни в работе");
        }

        log.info("Заказ кухни выполнен: kitchenOrderId={}", id);
        return kitchenOrderReadyProducer.send(order.getWaiterOrderNo())
                .thenApply(result -> new KitchenOrderStatusResponseDto(id, "DONE"));
    }

    private Map<String, Long> collectQuantities(OrderType request) {
        Map<String, Long> quantities = new HashMap<>();

        for (PositionType position : request.getPositions().getPosition()) {
            String dishName = position.getDishName();
            long quantity = position.getNum().longValueExact();

            if (dishName == null || dishName.isBlank()) {
                throw new IllegalArgumentException("Название блюда не должно быть пустым");
            }

            if (quantity <= 0) {
                throw new IllegalArgumentException("Количество порций должно быть положительным");
            }

            quantities.merge(dishName, quantity, Math::addExact);
        }

        if (quantities.isEmpty()) {
            throw new IllegalArgumentException("Заказ не должен быть пустым");
        }

        return quantities;
    }
}
