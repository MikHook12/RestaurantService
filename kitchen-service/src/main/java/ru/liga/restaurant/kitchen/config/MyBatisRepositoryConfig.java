package ru.liga.restaurant.kitchen.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import ru.liga.restaurant.kitchen.repository.DishRepository;

/**
 * Подключает MyBatis-репозиторий по умолчанию или при выборе mybatis.
 */
@Configuration
@ConditionalOnProperty(prefix = "kitchen.repository", name = "type", havingValue = "mybatis", matchIfMissing = true)
@MapperScan(basePackageClasses = DishRepository.class)
public class MyBatisRepositoryConfig {
}
