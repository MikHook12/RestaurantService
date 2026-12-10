package ru.liga.restaurant.waiter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

/**
 * Настройка XML-сообщений заказа.
 */
@Configuration
public class OrderXmlConfig {

    /**
     * Создаёт преобразователь заказа с проверкой по XSD.
     */
    @Bean
    @Primary
    public Jaxb2Marshaller orderMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.waiter.xml.order");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order.xsd"));
        return marshaller;
    }

    /**
     * Создаёт преобразователь XML отказа кухни.
     */
    @Bean
    public Jaxb2Marshaller orderErrorMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.waiter.xml.error");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order-error.xsd"));
        return marshaller;
    }

    /**
     * Создаёт преобразователь XML готовности заказа.
     */
    @Bean
    public Jaxb2Marshaller orderReadyMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ru.liga.restaurant.waiter.xml.ready");
        marshaller.setSchema(new ClassPathResource("schema/kafka/order-ready.xsd"));
        return marshaller;
    }
}
