package ru.liga.restaurant.waiter.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.OrderPosition;

import java.util.List;

/**
 * Хранение и поиск позиций заказов в базе данных.
 */
@Repository
public interface OrderPositionRepository extends JpaRepository<OrderPosition, Long> {

    /**
     * Проверяет использование позиции меню в заказах.
     */
    boolean existsByMenuId(Long menuId);

    /**
     * Возвращает позиции одного заказа.
     */
    List<OrderPosition> findByOrderId(Long orderId);

    /**
     * Возвращает позиции переданных заказов.
     */
    List<OrderPosition> findByOrderIdIn(List<Long> orderIds);
}
