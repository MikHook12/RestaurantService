package ru.liga.restaurant.waiter.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;

/**
 * Преобразование позиции меню в DTO и обратно.
 */
@Mapper(componentModel = "spring")
public interface MenuMapper {

    /**
     * Создаёт сущность из данных запроса.
     */
    @Mapping(target = "id", ignore = true)
    Menu toEntity(MenuRequestDto dto);

    /**
     * Преобразует сущность в DTO для ответа.
     */
    MenuResponseDto toDto(Menu menu);

    /**
     * Обновляет название и цену, сохраняя ID позиции меню.
     */
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Menu menu, MenuRequestDto dto);
}
