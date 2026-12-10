package ru.liga.restaurant.waiter.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

/**
 * Отмена нового заказа после отказа кухни.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderRejectionService {

    private final WaiterOrderRepository waiterOrderRepository;

    /**
     * Отменяет только новый заказ, не меняя завершённые и уже отменённые заказы.
     */
    @Transactional
    public void reject(Long orderNo, String reason) {
        int updated = waiterOrderRepository.updateStatusIfCurrent(orderNo, OrderStatus.NEW, OrderStatus.CANCELLED);
        if (updated == 1) {
            log.warn("Заказ отменён после отказа кухни: orderNo={}, reason={}", orderNo, reason);
        } else {
            log.info("Отказ кухни не изменил статус заказа: orderNo={}, reason={}", orderNo, reason);
        }
    }
}
