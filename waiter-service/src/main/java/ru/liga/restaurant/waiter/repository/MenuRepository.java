package ru.liga.restaurant.waiter.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.Menu;


/**
 * Хранение позиций меню в БД.
 */
@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

}
