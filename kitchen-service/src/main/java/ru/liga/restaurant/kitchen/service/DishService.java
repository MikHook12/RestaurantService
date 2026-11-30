package ru.liga.restaurant.kitchen.service;

import lombok.RequiredArgsConstructor;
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

@Service
@RequiredArgsConstructor
public class DishService {

    private final DishMapper mapper;
    private final DishRepository repository;

    public DishResponseDto createDish(DishRequestDto request) {
        return mapper.toDto(repository.save(mapper.toEntity(request)));
    }

    public DishResponseDto getDishInfo(Long id) {
        return mapper.toDto(getDish(id));
    }

    public DishResponseDto updateDishInfo(Long id, DishUpdateRequestDto request) {
        Dish dish = getDish(id);
        mapper.updateEntity(dish, request);
        return mapper.toDto(repository.save(dish));
    }

    public void delete(Long id) {
        getDish(id);
        repository.deleteById(id);
    }

    public KitchenCheckResponseDto checkOrder(KitchenCheckRequestDto request) {
        Map<String, Long> quantities = new HashMap<>();
        for (DishCheckRequestDto position : request.positions()) {
            quantities.merge(position.dishName(), position.quantity(), Long::sum);
        }

        for (Map.Entry<String, Long> position : quantities.entrySet()) {
            Dish dish = repository.findByShortName(position.getKey()).orElse(null);
            if (dish == null || dish.getBalance() < position.getValue()) {
                return new KitchenCheckResponseDto(false);
            }
        }
        return new KitchenCheckResponseDto(true);
    }

    private Dish getDish(Long id) {
        return repository.findById(id).orElseThrow(() -> new DishNotFoundException(id));
    }
}
