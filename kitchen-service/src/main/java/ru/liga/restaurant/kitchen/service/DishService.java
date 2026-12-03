package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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

    /**
     * Создаёт блюдо.
     */
    public DishResponseDto createDish(DishRequestDto request) {
        Dish dish = repository.save(mapper.toEntity(request));
        log.info("Блюдо создано: dishId={}, shortName={}", dish.getId(), dish.getShortName());
        return mapper.toDto(dish);
    }

    /**
     * Возвращает информацию о блюде.
     */
    public DishResponseDto getDishInfo(Long id) {
        return mapper.toDto(getDish(id));
    }

    /**
     * Обновляет данные блюда.
     */
    public DishResponseDto updateDishInfo(Long id, DishUpdateRequestDto request) {
        Dish dish = getDish(id);
        mapper.updateEntity(dish, request);
        Dish savedDish = repository.save(dish);
        log.info("Блюдо обновлено: dishId={}, dishComposition={}, cookingTime={}",
                savedDish.getId(), savedDish.getDishComposition(), savedDish.getCookingTime());
        return mapper.toDto(savedDish);
    }

    /**
     * Удаляет блюдо по ID.
     */
    public void delete(Long id) {
        getDish(id);
        repository.deleteById(id);
        log.info("Блюдо удалено: dishId={}", id);
    }

    /**
     * Проверяет суммарное количество порций по названиям блюд. Остатки не списывает.
     */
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
        return repository.findById(id).orElseThrow(() -> new DishNotFoundException(id));
    }
}
