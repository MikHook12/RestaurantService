package ru.liga.restaurant.waiter.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

/**
 * Принятие готового заказа от кухни.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderReadyService {

    private final WaiterOrderRepository waiterOrderRepository;

    /**
     * Меняет статус подтверждённого заказа на READY.
     */
    @Transactional
    public void markReady(Long orderNo) {
        int updated = waiterOrderRepository.updateStatusIfCurrent(orderNo, OrderStatus.CONFIRMED, OrderStatus.READY);
        if (updated == 1) {
            log.info("Готовый заказ принят от кухни: orderNo={}", orderNo);
        } else {
            log.info("Сообщение готовности не изменило статус заказа: orderNo={}", orderNo);
        }
    }
}
