package ru.liga.restaurant.waiter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:waiter-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
class WaiterServiceApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void migrationsCreateTablesAndForeignKeys() {
        jdbcTemplate.update("INSERT INTO waiter.waiter_account VALUES (1, 'Иванов Иван', CURRENT_TIMESTAMP)");
        jdbcTemplate.update("INSERT INTO waiter.menu VALUES (1, 'Суп', 250.50)");
        jdbcTemplate.update("INSERT INTO waiter.waiter_order VALUES (1, 'NEW', CURRENT_TIMESTAMP, 1, '5')");
        jdbcTemplate.update("INSERT INTO waiter.order_positions VALUES (1, 2, 1, 1)");

        assertEquals(1L, jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM waiter.order_positions p
                JOIN waiter.waiter_order o ON o.order_no = p.order_no
                JOIN waiter.waiter_account a ON a.waiter_id = o.waiter_id
                JOIN waiter.menu m ON m.id = p.menu_position_id
                """, Long.class));
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO waiter.order_positions VALUES (2, 1, 999, 1)"));
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO waiter.order_positions VALUES (3, 1, 1, 999)"));
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO waiter.waiter_order VALUES (2, 'NEW', CURRENT_TIMESTAMP, 999, '5')"));
    }
}
