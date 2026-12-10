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
     * Находит заказ по идентификатору кухни.
     */
    KitchenOrder findById(@Param("id") Long id);

    /**
     * Переводит заказ из NEW в IN_PROGRESS.
     */
    int start(@Param("id") Long id);

    /**
     * Переводит заказ из IN_PROGRESS в DONE.
     */
    int complete(@Param("id") Long id);

    /**
     * Сохраняет позицию заказа кухни.
     */
    void insertPosition(@Param("position") OrderToDish position);
}
