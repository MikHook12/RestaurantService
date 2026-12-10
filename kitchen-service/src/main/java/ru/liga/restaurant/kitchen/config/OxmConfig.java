package ru.liga.restaurant.kitchen.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
    @Primary
    public Jaxb2Marshaller jaxb2Marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.kitchen.xml");
        marshaller.setSchema(new ClassPathResource("schema/dish.xsd"));
        return marshaller;
    }

    /**
     * Создаёт преобразователь XML для модели заказа.
     */
    @Bean
    public Jaxb2Marshaller orderMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.kitchen.xml.order");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order.xsd"));
        return marshaller;
    }

    /**
     * Создаёт преобразователь XML отказа кухни.
     */
    @Bean
    public Jaxb2Marshaller orderErrorMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.kitchen.xml.error");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order-error.xsd"));
        return marshaller;
    }

    /**
     * Создаёт преобразователь XML готовности заказа.
     */
    @Bean
    public Jaxb2Marshaller orderReadyMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.kitchen.xml.ready");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order-ready.xsd"));
        return marshaller;
    }
}
