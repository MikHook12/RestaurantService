package ru.liga.restaurant.kitchen.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.xml.error.ErrorResponseType;
import ru.liga.restaurant.kitchen.xml.error.ObjectFactory;

import java.io.StringWriter;
import java.math.BigInteger;
import javax.xml.transform.stream.StreamResult;

/**
 * Формирование XML отказа кухни по XSD.
 */
@Service
public class OrderErrorXmlService {

    private final Jaxb2Marshaller marshaller;

    public OrderErrorXmlService(@Qualifier("orderErrorMarshaller") Jaxb2Marshaller marshaller) {
        this.marshaller = marshaller;
    }

    /**
     * Преобразует номер заказа и причину отказа в XML.
     */
    public String toXml(Long orderNo, String errorMessage) {
        ErrorResponseType error = new ErrorResponseType();
        error.setOrderNo(BigInteger.valueOf(orderNo));
        error.setErrorMessage(errorMessage);

        StringWriter writer = new StringWriter();
        marshaller.marshal(new ObjectFactory().createErrorResponse(error), new StreamResult(writer));
        return writer.toString();
    }
}
