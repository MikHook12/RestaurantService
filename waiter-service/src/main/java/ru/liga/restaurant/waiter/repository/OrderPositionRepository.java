package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderPosition;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Хранение и поиск позиций заказов в памяти.
 */
@Repository
public class OrderPositionRepository extends InMemoryRepository<OrderPosition> {

    public boolean existsByMenuPositionId(Long menuPositionId) {
        return exists(position -> menuPositionId.equals(position.getMenuPositionId()));
    }

    public List<OrderPosition> findByOrderIdIn(List<Long> orderIds) {
        Set<Long> ids = new HashSet<>(orderIds);
        return findAll(position -> ids.contains(position.getOrderId()));
    }

    public List<OrderPosition> findByOrderId(Long orderId) {
        return findAll(position -> orderId.equals(position.getOrderId()));
    }
}
