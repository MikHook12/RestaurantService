package ru.liga.restaurant.kitchen.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;

/**
 * Преобразование блюда в DTO и обратно.
 */
@Mapper(componentModel = "spring")
public interface DishMapper {

    /**
     * Создаёт сущность из данных запроса.
     */
    @Mapping(target = "id", ignore = true)
    Dish toEntity(DishRequestDto dto);

    /**
     * Преобразует сущность в DTO для ответа.
     */
    DishResponseDto toDto(Dish dish);

    /**
     * Обновляет только состав и время приготовления. ID, название и остаток сохраняются.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "shortName", ignore = true)
    void updateEntity(@MappingTarget Dish dish, DishUpdateRequestDto request);

    /**
     * Преобразует XML-модель в DTO создания блюда.
     */
    @Mapping(target = "dishComposition", source = "composition")
    DishRequestDto toRequestDish(ru.liga.restaurant.kitchen.xml.Dish dish);

    /**
     * Преобразует DTO ответа в XML-модель блюда.
     */
    @Mapping(target = "composition", source = "dishComposition")
    ru.liga.restaurant.kitchen.xml.Dish toXmlDish(DishResponseDto dto);

}
