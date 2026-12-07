package ru.liga.restaurant.kitchen.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

/**
 * Настройка преобразования XML и проверки по XSD.
 */
@Configuration
public class OxmConfig {

    /**
     * Создаёт преобразователь XML для модели блюда.
     */
    @Bean
    public Jaxb2Marshaller jaxb2Marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.kitchen.xml");
        marshaller.setSchema(new ClassPathResource("schema/dish.xsd"));
        return marshaller;
    }
}
