package ru.liga.restaurant.waiter.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.WaiterAccount;

/**
 * Хранение и поиск официантов в базе данных.
 */

@Repository
public interface WaiterAccountRepository
        extends JpaRepository<WaiterAccount, Long> {
}