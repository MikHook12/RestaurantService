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
                dto.getDishName(),
                dto.getCost());
    }


    public MenuResponseDto toDto(Menu Menu) {
        return new MenuResponseDto(
                Menu.getId(),
                Menu.getDishName(),
                Menu.getCost());
    }


    public void updateEntity(Menu Menu, MenuRequestDto dto) {
        Menu.setCost(dto.getCost());
        Menu.setDishName(dto.getDishName());

    }
}
