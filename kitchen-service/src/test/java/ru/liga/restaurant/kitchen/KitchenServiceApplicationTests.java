package ru.liga.restaurant.kitchen;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.kitchen.entity.KitchenOrder;
import ru.liga.restaurant.kitchen.entity.OrderToDish;
import ru.liga.restaurant.kitchen.repository.KitchenOrderRepository;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Проверка запуска сервиса.
 */
@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml",
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@Testcontainers
class KitchenServiceApplicationTests {

    @Container
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private KitchenOrderRepository orderRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Передаёт Spring настройки тестовой базы данных.
     *
     * @param registry настройки тестового окружения
     */
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    /**
     * Проверяет запуск контекста приложения.
     */
    @Test
    void contextLoads() {
    }

    /**
     * Проверяет генерацию ID, сохранение позиции и защиту от повторного заказа.
     */
    @Test
    @Transactional
    void shouldSaveKitchenOrderAndIgnoreDuplicate() {
        KitchenOrder order = new KitchenOrder(null, 1L, "NEW", OffsetDateTime.now());
        assertEquals(1, orderRepository.insertIfAbsent(order));
        assertNotNull(order.getId());

        Long dishId = jdbcTemplate.queryForObject("""
                INSERT INTO kitchen.dish (balance, short_name, dish_composition, cooking_time)
                VALUES (1, 'Борщ', 'Свёкла', 1)
                RETURNING dish_id
                """, Long.class);
        orderRepository.insertPosition(new OrderToDish(order.getId(), dishId, 1L));

        KitchenOrder duplicate = new KitchenOrder(null, 1L, "NEW", OffsetDateTime.now());
        assertEquals(0, orderRepository.insertIfAbsent(duplicate));
        assertEquals(1L, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM kitchen.kitchen_order WHERE waiter_order_no = 1", Long.class));
        assertEquals(1L, jdbcTemplate.queryForObject(
                "SELECT dishes_number FROM kitchen.order_to_dish WHERE kitchen_order_id = ? AND dish_id = ?",
                Long.class, order.getId(), dishId));
    }

}
