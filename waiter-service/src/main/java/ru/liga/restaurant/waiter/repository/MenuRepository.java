package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.Menu;

/**
 * Хранение позиций меню в памяти.
 */
@Repository
public class MenuRepository extends InMemoryRepository<Menu> {
}
