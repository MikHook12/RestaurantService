package ru.liga.restaurant.kitchen.repository;

import org.apache.ibatis.annotations.Param;
import ru.liga.restaurant.kitchen.entity.Dish;

import java.util.Collection;
import java.util.List;

/**
 * Операции хранения и поиска блюд.
 */
public interface DishRepository {

    /**
     * Возвращает блюдо по ID или null, если оно отсутствует.
     */
    Dish findById(@Param("id") Long id);

    /**
     * Сохраняет блюдо и назначает сгенерированный ID.
     */
    int insert(Dish dish);

    /**
     * Обновляет состав и время приготовления блюда.
     */
    int update(Dish dish);

    /**
     * Удаляет блюдо по ID.
     */
    int deleteById(@Param("id") Long id);

    /**
     * Возвращает блюда с переданными названиями.
     */
    List<Dish> findByShortNameIn(@Param("shortNames") Collection<String> shortNames);
}
