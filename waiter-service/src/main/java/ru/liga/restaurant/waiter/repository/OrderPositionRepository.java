package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderPosition;

@Repository
public class OrderPositionRepository extends InMemoryRepository<OrderPosition> {
}
