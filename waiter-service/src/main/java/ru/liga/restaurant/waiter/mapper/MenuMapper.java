package ru.liga.restaurant.waiter.mapper;

import org.springframework.stereotype.Component;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;

@Component
public class MenuMapper {

    public Menu toEntity(MenuRequestDto dto) {
        return new Menu(
                null,
                dto.dishId(),
                dto.dishName(),
                dto.cost());
    }


    public MenuResponseDto toDto(Menu menu) {
        return new MenuResponseDto(
                menu.getId(),
                menu.getDishId(),
                menu.getDishName(),
                menu.getCost());
    }


    public void updateEntity(Menu menu, MenuRequestDto dto) {
        menu.setDishId(dto.dishId());
        menu.setCost(dto.cost());
        menu.setDishName(dto.dishName());

    }
}
