package ru.liga.restaurant.waiter.service.xml;

import jakarta.xml.bind.JAXBElement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.xml.ready.OrderType;

import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;

/**
 * Чтение XML готовности заказа с проверкой по XSD.
 */
@Service
public class OrderReadyXmlService {

    private final Jaxb2Marshaller marshaller;

    public OrderReadyXmlService(@Qualifier("orderReadyMarshaller") Jaxb2Marshaller marshaller) {
        this.marshaller = marshaller;
    }

    /**
     * Преобразует XML в номер готового заказа.
     */
    public OrderType fromXml(String xml) {
        StreamSource source = new StreamSource(new StringReader(xml));
        JAXBElement<?> element = (JAXBElement<?>) marshaller.unmarshal(source);
        return (OrderType) element.getValue();
    }
}
