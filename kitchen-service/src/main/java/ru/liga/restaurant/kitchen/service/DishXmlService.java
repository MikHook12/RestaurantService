package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.xml.Dish;

import java.io.StringReader;
import java.io.StringWriter;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

/**
 * Преобразование XML-документа блюда в объект и обратно.
 */
@Service
@RequiredArgsConstructor
public class DishXmlService {

    private final Jaxb2Marshaller marshaller;

    /**
     * Читает XML блюда с проверкой по XSD.
     */
    public Dish fromXml(String xml) {
        StringReader stringReader = new StringReader(xml);
        StreamSource streamSource = new StreamSource(stringReader);
        return (Dish) marshaller.unmarshal(streamSource);
    }

    /**
     * Формирует XML блюда с проверкой по XSD.
     */
    public String toXml(Dish dish) {
        StringWriter writer = new StringWriter();
        StreamResult result = new StreamResult(writer);
        marshaller.marshal(dish, result);
        return writer.toString();
    }
}
