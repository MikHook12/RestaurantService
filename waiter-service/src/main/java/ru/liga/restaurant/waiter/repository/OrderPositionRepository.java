package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderPosition;

import java.util.List;

@Repository
public class OrderPositionRepository extends InMemoryRepository<OrderPosition> {

    public boolean existsByMenuPositionId(Long menuPositionId) {
        return findAll().stream()
                .anyMatch(position -> menuPositionId.equals(position.getMenuPositionId()));
    }

    public List<OrderPosition> findByOrderId(Long orderId) {
        return findAll().stream()
                .filter(position -> orderId.equals(position.getOrderId()))
                .toList();
    }
}
