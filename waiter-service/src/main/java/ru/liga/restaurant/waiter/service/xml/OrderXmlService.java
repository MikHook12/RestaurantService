package ru.liga.restaurant.waiter.service.xml;

import lombok.RequiredArgsConstructor;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.xml.order.ObjectFactory;
import ru.liga.restaurant.waiter.xml.order.OrderType;

import java.io.StringWriter;
import javax.xml.transform.stream.StreamResult;

/**
 * Преобразование заказа в XML для отправки на кухню.
 */
@Service
@RequiredArgsConstructor
public class OrderXmlService {

    private final Jaxb2Marshaller orderMarshaller;

    /**
     * Формирует XML заказа с проверкой по XSD.
     */
    public String toXml(OrderType order) {
        StringWriter writer = new StringWriter();
        ObjectFactory factory = new ObjectFactory();

        orderMarshaller.marshal(factory.createOrder(order), new StreamResult(writer));

        return writer.toString();
    }
}