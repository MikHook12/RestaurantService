package ru.liga.restaurant.kitchen;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Проверка запуска сервиса.
 */
@SpringBootTest(properties = "spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml")
@Testcontainers
class KitchenServiceApplicationTests {

    @Container
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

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
}
