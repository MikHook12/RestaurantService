package ru.liga.restaurant.waiter.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;


/**
 * Хранение и поиск заказов в базе данных.
 */
@Repository
public interface WaiterOrderRepository extends JpaRepository<WaiterOrder, Long> {

    /**
     * Возвращает страницу заказов с указанным статусом.
     */

    Page<WaiterOrder> findByStatus(OrderStatus status, Pageable pageable);


}
