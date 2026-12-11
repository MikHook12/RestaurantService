package ru.liga.restaurant.waiter.service.xml;

import jakarta.xml.bind.JAXBElement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.waiter.xml.error.ErrorResponseType;

import java.io.StringReader;
import javax.xml.transform.stream.StreamSource;

/**
 * Чтение XML отказа кухни с проверкой по XSD.
 */
@Service
public class OrderErrorXmlService {

    private final Jaxb2Marshaller marshaller;

    public OrderErrorXmlService(@Qualifier("orderErrorMarshaller") Jaxb2Marshaller marshaller) {
        this.marshaller = marshaller;
    }

    /**
     * Преобразует XML в данные отказа кухни.
     */
    public ErrorResponseType fromXml(String xml) {
        StreamSource source = new StreamSource(new StringReader(xml));
        JAXBElement<?> element = (JAXBElement<?>) marshaller.unmarshal(source);
        return (ErrorResponseType) element.getValue();
    }
}
