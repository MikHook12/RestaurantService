package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.WaiterOrder;

@Repository
public class WaiterOrderRepository extends InMemoryRepository<WaiterOrder> {
}
