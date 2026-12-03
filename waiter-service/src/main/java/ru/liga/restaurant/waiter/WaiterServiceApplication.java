package ru.liga.restaurant.waiter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Запуск сервиса официантов.
 */
@SpringBootApplication
@EnableFeignClients
public class WaiterServiceApplication {

    /**
     * Запускает приложение.
     */
    public static void main(String[] args) {
        SpringApplication.run(WaiterServiceApplication.class, args);
    }
}
