package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.kitchen.dto.request.DishCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;
import ru.liga.restaurant.kitchen.exception.DishNotFoundException;
import ru.liga.restaurant.kitchen.mapper.DishMapper;
import ru.liga.restaurant.kitchen.repository.DishRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * Работа с блюдами и проверка остатков на кухне.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DishService {

    private final DishMapper mapper;
    private final DishRepository repository;
    private final DishXmlService xmlService;

    /**
     * Создаёт блюдо.
     */

    @Transactional
    public DishResponseDto createDish(DishRequestDto request) {
        Dish dish = mapper.toEntity(request);
        repository.insert(dish);
        log.info("Блюдо создано: dishId={}, shortName={}", dish.getId(), dish.getShortName());
        return mapper.toDto(dish);
    }

    /**
     * Возвращает информацию о блюде.
     */
    @Transactional(readOnly = true)
    public DishResponseDto getDishInfo(Long id) {
        return mapper.toDto(getDish(id));
    }

    /**
     * Обновляет данные блюда.
     */
    @Transactional
    public DishResponseDto updateDishInfo(Long id, DishUpdateRequestDto request) {
        Dish dish = getDish(id);
        mapper.updateEntity(dish, request);
        repository.update(dish);
        log.info("Блюдо обновлено: dishId={}, dishComposition={}, cookingTime={}",
                dish.getId(), dish.getDishComposition(), dish.getCookingTime());
        return mapper.toDto(dish);
    }

    /**
     * Удаляет блюдо по ID.
     */
    @Transactional
    public void delete(Long id) {
        getDish(id);
        repository.deleteById(id);
        log.info("Блюдо удалено: dishId={}", id);
    }

    /**
     * Проверяет суммарное количество порций по названиям блюд. Остатки не списывает.
     */
    @Transactional(readOnly = true)
    public KitchenCheckResponseDto checkOrder(KitchenCheckRequestDto request) {
        Map<String, Long> quantities = new HashMap<>();
        for (DishCheckRequestDto position : request.positions()) {
            log.debug("Позиция = {}", position);
            quantities.merge(position.dishName(), position.quantity(), Long::sum);
        }

        Map<String, Dish> dishesByName = new HashMap<>();
        for (Dish dish : repository.findByShortNameIn(quantities.keySet())) {
            dishesByName.putIfAbsent(dish.getShortName(), dish);
        }

        for (Map.Entry<String, Long> position : quantities.entrySet()) {
            Dish dish = dishesByName.get(position.getKey());
            if (dish == null) {
                log.warn("Блюдо не найдено: dishName={}", position.getKey());
                return new KitchenCheckResponseDto(false);
            }

            if (dish.getBalance() < position.getValue()) {
                log.warn("Недостаточно порций: dishName={}, available={}, requested={}",
                        dish.getShortName(), dish.getBalance(), position.getValue());
                return new KitchenCheckResponseDto(false);
            }
        }
        return new KitchenCheckResponseDto(true);
    }

    private Dish getDish(Long id) {
       Dish dish = repository.findById(id);
        if (dish == null) {
            throw new DishNotFoundException(id);
        }
        return dish;
    }

    /**
     * Создаёт блюдо из XML-документа.
     */
    @Transactional
    public DishResponseDto createDishFromXml(String xml) {
        log.debug("Создание блюда из XML");
        var dish = xmlService.fromXml(xml);
        DishRequestDto dishRequestDto = mapper.toRequestDish(dish);
        return createDish(dishRequestDto);
    }

    /**
     * Возвращает XML-документ блюда по ID.
     */
    @Transactional(readOnly = true)
    public String getDishXmlById(Long id) {
        log.debug("Получение блюда в формате XML: dishId={}", id);
        DishResponseDto response = getDishInfo(id);
        var dish = mapper.toXmlDish(response);
        String xml = xmlService.toXml(dish);
        log.debug("XML-документ блюда сформирован: dishId={}", id);
        return xml;
    }
}
