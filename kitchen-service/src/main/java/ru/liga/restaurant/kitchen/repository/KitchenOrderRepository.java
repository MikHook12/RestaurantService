package ru.liga.restaurant.kitchen.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ru.liga.restaurant.kitchen.entity.KitchenOrder;
import ru.liga.restaurant.kitchen.entity.OrderToDish;

/**
 * Сохранение заказов кухни и их позиций.
 */
@Mapper
public interface KitchenOrderRepository {

    /**
     * Создаёт заказ, если заказ официанта ещё не был принят.
     */
    int insertIfAbsent(KitchenOrder order);

    /**
     * Сохраняет позицию заказа кухни.
     */
    void insertPosition(@Param("position") OrderToDish position);
}
