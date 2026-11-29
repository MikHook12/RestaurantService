package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.liga.restaurant.kitchen.dto.request.DishCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;
import ru.liga.restaurant.kitchen.exception.DishNotFoundException;
import ru.liga.restaurant.kitchen.mapper.DishMapper;
import ru.liga.restaurant.kitchen.repository.DishRepository;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DishService {

    private final DishMapper mapper;
    private final DishRepository repository;

    public DishResponseDto createDish(DishRequestDto request) {
        Dish dish = repository.save(mapper.toEntity(request));
        return mapper.toDto(dish);
    }

    public DishResponseDto getDishInfo(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new DishNotFoundException(id));
    }

    public DishResponseDto updateDishInfo(Long id, DishRequestDto request) {
        Dish dish = repository.findById(id)
                .orElseThrow(() -> new DishNotFoundException(id));

        mapper.updateEntity(dish, request);
        return mapper.toDto(repository.save(dish));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new DishNotFoundException(id);
        }
        repository.deleteById(id);
    }


    public KitchenCheckResponseDto checkOrder(KitchenCheckRequestDto request) {


        Map<Long, Long> quantities = new HashMap<>();

        for (DishCheckRequestDto position : request.positions()) {
            Long dishId = position.dishId();
            Long quantity = position.quantity();

            quantities.merge(dishId, quantity, Long::sum);
        }

        for (Long dishId : quantities.keySet()) {

            Dish dish = repository.findById(dishId).orElse(null);

            if (dish == null || dish.getBalance() < quantities.get(dishId)) {
                return new KitchenCheckResponseDto(false);
            }
        }

        return new KitchenCheckResponseDto(true);

    }

//    я остановился на написании метода для Проверки возможности приготовления заказа кухней
//    Задача: разобраться с методом, написать контроллеры для всех методов сервиса, подключить feign
//
}
