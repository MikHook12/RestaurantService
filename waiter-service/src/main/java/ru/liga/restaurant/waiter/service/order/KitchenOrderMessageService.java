package ru.liga.restaurant.waiter.service.order;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;
import ru.liga.restaurant.waiter.service.xml.OrderXmlService;
import ru.liga.restaurant.waiter.xml.order.OrderType;
import ru.liga.restaurant.waiter.xml.order.PositionType;
import ru.liga.restaurant.waiter.xml.order.PositionsType;

import java.math.BigInteger;

/**
 * Формирование XML-сообщения сохранённого заказа.
 */
@Service
@RequiredArgsConstructor
public class KitchenOrderMessageService {

    private final WaiterOrderRepository waiterOrderRepository;
    private final OrderPositionRepository orderPositionRepository;
    private final OrderXmlService orderXmlService;

    /**
     * Загружает заказ и формирует XML для кухни.
     */
    @Transactional(readOnly = true)
    public String createXml(Long orderId) {
        WaiterOrder waiterOrder = waiterOrderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        if (waiterOrder.getStatus() != OrderStatus.NEW) {
            throw new IllegalArgumentException("Отправить на кухню можно только новый заказ");
        }

        PositionsType positions = new PositionsType();

        for (OrderPosition position : orderPositionRepository.findByOrderId(orderId)) {
            PositionType xmlPosition = new PositionType();
            xmlPosition.setDishName(position.getMenu().getDishName());
            xmlPosition.setNum(BigInteger.valueOf(position.getDishNum()));
            positions.getPosition().add(xmlPosition);
        }

        if (positions.getPosition().isEmpty()) {
            throw new IllegalArgumentException("Нельзя отправить заказ без позиций");
        }

        OrderType order = new OrderType();
        order.setOrderNo(BigInteger.valueOf(orderId));
        order.setPositions(positions);

        return orderXmlService.toXml(order);
    }
}