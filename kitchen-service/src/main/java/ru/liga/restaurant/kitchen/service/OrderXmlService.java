package ru.liga.restaurant.kitchen.service;

import jakarta.xml.bind.JAXBElement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.xml.order.OrderType;

import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;

/**
 * Преобразование XML заказа в Java-объект.
 */
@Service
public class OrderXmlService {

    private final Jaxb2Marshaller orderMarshaller;

    public OrderXmlService(@Qualifier("orderMarshaller") Jaxb2Marshaller orderMarshaller) {
        this.orderMarshaller = orderMarshaller;
    }

    /**
     * Читает XML заказа с проверкой по XSD.
     */
    public OrderType fromXml(String xml) {
        StringReader reader = new StringReader(xml);
        StreamSource source = new StreamSource(reader);

        JAXBElement<?> element = (JAXBElement<?>) orderMarshaller.unmarshal(source);

        return (OrderType) element.getValue();
    }
}