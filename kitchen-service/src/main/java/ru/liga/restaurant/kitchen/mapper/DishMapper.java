package ru.liga.restaurant.kitchen.mapper;

import org.springframework.stereotype.Component;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;

@Component
public class DishMapper {
    public Dish toEntity(DishRequestDto dto) {
        return new Dish(
                null,
                dto.balance(),
                dto.shortName(),
                dto.dishComposition(),
                dto.cookingTime());
    }


    public DishResponseDto toDto(Dish dish) {
        return new DishResponseDto(
                dish.getId(),
                dish.getBalance(),
                dish.getShortName(),
                dish.getDishComposition(),
                dish.getCookingTime());


    }

    public void updateEntity(Dish dish, DishUpdateRequestDto request){
        dish.setDishComposition(request.dishComposition());
        dish.setCookingTime(request.cookingTime());

    }


}
