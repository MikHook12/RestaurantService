package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;

import java.util.List;

/**
 * Хранение и поиск заказов в памяти.
 */
@Repository
public class WaiterOrderRepository extends InMemoryRepository<WaiterOrder> {

    /**
     * Возвращает страницу заказов с указанным статусом.
     */
    public List<WaiterOrder> findByStatus(OrderStatus status, int page, int size) {
        return findAll(order -> order.getStatus() == status, page, size);
    }

    /**
     * Возвращает количество заказов с указанным статусом.
     */
    public long countByStatus(OrderStatus status) {
        return count(order -> order.getStatus() == status);
    }
}
