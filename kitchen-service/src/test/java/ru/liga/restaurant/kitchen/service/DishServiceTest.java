package ru.liga.restaurant.kitchen.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.liga.restaurant.kitchen.dto.request.DishCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishRequestDto;
import ru.liga.restaurant.kitchen.dto.request.DishUpdateRequestDto;
import ru.liga.restaurant.kitchen.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.kitchen.entity.Dish;
import ru.liga.restaurant.kitchen.dto.response.DishResponseDto;
import ru.liga.restaurant.kitchen.exception.DishNotFoundException;
import ru.liga.restaurant.kitchen.mapper.DishMapper;
import ru.liga.restaurant.kitchen.repository.DishRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishServiceTest {

    @Mock
    private DishRepository repository;

    @Mock
    private DishMapper mapper;

    @InjectMocks
    private DishService service;

    @Test
    void checkOrderShouldReturnTrueWhenEnoughDishes() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto("Борщ", 2L))
        );

        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);

        when(repository.findByShortNameIn(Set.of("Борщ")))
                .thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
    }

    @Test
    void createDishShouldSaveDishAndReturnResponse() {
        DishRequestDto request = new DishRequestDto(5L, "Борщ", "Свёкла, капуста", 20);
        Dish dish = new Dish(null, 5L, "Борщ", "Свёкла, капуста", 20);
        Dish savedDish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        DishResponseDto expected = new DishResponseDto(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(mapper.toEntity(request)).thenReturn(dish);
        when(repository.save(dish)).thenReturn(savedDish);
        when(mapper.toDto(savedDish)).thenReturn(expected);

        DishResponseDto response = service.createDish(request);

        assertEquals(expected, response);
        verify(repository).save(dish);
    }

    @Test
    void getDishInfoShouldReturnDishWhenFound() {
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        DishResponseDto expected = new DishResponseDto(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findById(1L)).thenReturn(Optional.of(dish));
        when(mapper.toDto(dish)).thenReturn(expected);

        DishResponseDto response = service.getDishInfo(1L);

        assertEquals(expected, response);
    }

    @Test
    void getDishInfoShouldThrowWhenDishNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DishNotFoundException.class, () -> service.getDishInfo(1L));

        verifyNoInteractions(mapper);
    }

    @Test
    void updateDishInfoShouldUpdateAndSaveDish() {
        DishUpdateRequestDto request = new DishUpdateRequestDto("Свёкла, капуста, зелень", 25);
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        Dish savedDish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста, зелень", 25);
        DishResponseDto expected = new DishResponseDto(1L, 5L, "Борщ", "Свёкла, капуста, зелень", 25);
        when(repository.findById(1L)).thenReturn(Optional.of(dish));
        when(repository.save(dish)).thenReturn(savedDish);
        when(mapper.toDto(savedDish)).thenReturn(expected);

        DishResponseDto response = service.updateDishInfo(1L, request);

        assertEquals(expected, response);
        verify(mapper).updateEntity(dish, request);
        verify(repository).save(dish);
    }

    @Test
    void updateDishInfoShouldThrowWhenDishNotFound() {
        DishUpdateRequestDto request = new DishUpdateRequestDto("Свёкла, капуста, зелень", 25);
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DishNotFoundException.class, () -> service.updateDishInfo(1L, request));

        verifyNoInteractions(mapper);
        verify(repository, never()).save(any(Dish.class));
    }

    @Test
    void deleteShouldRemoveExistingDish() {
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findById(1L)).thenReturn(Optional.of(dish));

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowWhenDishNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DishNotFoundException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
    }

    @Test
    void checkOrderShouldReturnTrueWhenAllDishesHaveEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 2L),
                new DishCheckRequestDto("Салат", 3L)
        ));
        Dish soup = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        Dish salad = new Dish(2L, 4L, "Салат", "Огурцы, помидоры", 10);
        when(repository.findByShortNameIn(Set.of("Борщ", "Салат")))
                .thenReturn(List.of(soup, salad));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
        assertEquals(5L, soup.getBalance());
        assertEquals(4L, salad.getBalance());
        verify(repository, never()).save(any(Dish.class));
    }

    @Test
    void checkOrderShouldReturnTrueWhenBalanceEqualsQuantity() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto("Борщ", 5L))
        );
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findByShortNameIn(Set.of("Борщ"))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
    }

    @Test
    void checkOrderShouldReturnFalseWhenOneDishHasNotEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 2L),
                new DishCheckRequestDto("Салат", 3L)
        ));
        Dish soup = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        Dish salad = new Dish(2L, 1L, "Салат", "Огурцы, помидоры", 10);
        when(repository.findByShortNameIn(Set.of("Борщ", "Салат")))
                .thenReturn(List.of(soup, salad));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    @Test
    void checkOrderShouldReturnFalseWhenDishNotFound() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto("Борщ", 2L))
        );
        when(repository.findByShortNameIn(Set.of("Борщ"))).thenReturn(List.of());

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    @Test
    void checkOrderShouldReturnFalseWhenOnlySomeDishesFound() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 2L),
                new DishCheckRequestDto("Салат", 1L)
        ));
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findByShortNameIn(Set.of("Борщ", "Салат")))
                .thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    @Test
    void checkOrderShouldSumQuantitiesWhenDishAppearsSeveralTimes() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 3L),
                new DishCheckRequestDto("Борщ", 3L)
        ));
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findByShortNameIn(Set.of("Борщ"))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    @Test
    void checkOrderShouldReturnTrueWhenRepeatedDishHasEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 2L),
                new DishCheckRequestDto("Борщ", 3L)
        ));
        Dish dish = new Dish(1L, 5L, "Борщ", "Свёкла, капуста", 20);
        when(repository.findByShortNameIn(Set.of("Борщ"))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
        verify(repository).findByShortNameIn(Set.of("Борщ"));
    }
}
