package ru.liga.restaurant.kitchen.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.xml.ready.ObjectFactory;
import ru.liga.restaurant.kitchen.xml.ready.OrderType;

import java.io.StringWriter;
import java.math.BigInteger;
import javax.xml.transform.stream.StreamResult;

/**
 * Формирование XML готовности заказа по XSD.
 */
@Service
public class OrderReadyXmlService {

    private final Jaxb2Marshaller marshaller;

    public OrderReadyXmlService(@Qualifier("orderReadyMarshaller") Jaxb2Marshaller marshaller) {
        this.marshaller = marshaller;
    }

    /**
     * Преобразует номер заказа официанта в XML готовности.
     */
    public String toXml(Long orderNo) {
        OrderType order = new OrderType();
        order.setOrderNo(BigInteger.valueOf(orderNo));

        StringWriter writer = new StringWriter();
        marshaller.marshal(new ObjectFactory().createOrder(order), new StreamResult(writer));
        return writer.toString();
    }
}
