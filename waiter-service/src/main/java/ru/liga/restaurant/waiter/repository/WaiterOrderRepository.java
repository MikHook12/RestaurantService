package ru.liga.restaurant.waiter.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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


    /**
     * Атомарно меняет статус, если он ещё соответствует ожидаемому.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE WaiterOrder o SET o.status = :newStatus WHERE o.id = :id AND o.status = :currentStatus")
    int updateStatusIfCurrent(@Param("id") Long id,
                              @Param("currentStatus") OrderStatus currentStatus,
                              @Param("newStatus") OrderStatus newStatus);

}
