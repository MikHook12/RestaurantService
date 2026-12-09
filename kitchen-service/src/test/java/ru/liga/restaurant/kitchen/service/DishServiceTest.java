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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * Unit-тесты сервиса кухни.
 */
@ExtendWith(MockitoExtension.class)
class DishServiceTest {

    private static final String SOUP_NAME = "Борщ";
    private static final String SOUP_COMPOSITION = "Свёкла, капуста";
    private static final String UPDATED_COMPOSITION = "Свёкла, капуста, зелень";
    private static final String SALAD_NAME = "Салат";
    private static final long SOUP_BALANCE = 5L;
    private static final int SOUP_COOKING_TIME = 20;
    private static final int UPDATED_COOKING_TIME = 25;
    private static final long SALAD_BALANCE = 4L;
    private static final int SALAD_COOKING_TIME = 10;
    private static final long REQUESTED_PORTIONS = 3L;

    @Mock
    private DishRepository repository;

    @Mock
    private DishMapper mapper;

    @InjectMocks
    private DishService service;

    /**
     * Проверяет отсутствие обращений к репозиторию при пустом списке позиций.
     */
    @Test
    void checkOrderShouldSkipRepositoryWhenPositionsEmpty() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of());

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
        verifyNoInteractions(repository);
    }

    /**
     * Проверяет разрешение приготовления при достаточном остатке.
     */
    @Test
    void checkOrderShouldReturnTrueWhenEnoughDishes() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto(SOUP_NAME, 2L))
        );

        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);

        when(repository.findByShortNameIn(Set.of(SOUP_NAME)))
                .thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
    }

    /**
     * Проверяет сохранение блюда и возврат ответа.
     */
    @Test
    void createDishShouldSaveDishAndReturnResponse() {
        DishRequestDto request = new DishRequestDto(SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        Dish dish = new Dish(null, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        DishResponseDto expected = new DishResponseDto(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(mapper.toEntity(request)).thenReturn(dish);
        doAnswer(invocation -> {
            dish.setId(1L);
            return 1;
        }).when(repository).insert(dish);
        when(mapper.toDto(dish)).thenReturn(expected);

        DishResponseDto response = service.createDish(request);

        assertEquals(expected, response);
        assertEquals(1L, dish.getId());
        verify(repository).insert(dish);
    }

    /**
     * Проверяет получение существующего блюда.
     */
    @Test
    void getDishInfoShouldReturnDishWhenFound() {
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        DishResponseDto expected = new DishResponseDto(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findById(1L)).thenReturn(dish);
        when(mapper.toDto(dish)).thenReturn(expected);

        DishResponseDto response = service.getDishInfo(1L);

        assertEquals(expected, response);
    }

    /**
     * Проверяет ошибку при отсутствии блюда.
     */
    @Test
    void getDishInfoShouldThrowWhenDishNotFound() {
        when(repository.findById(1L)).thenReturn(null);

        assertThrows(DishNotFoundException.class, () -> service.getDishInfo(1L));

        verifyNoInteractions(mapper);
    }

    /**
     * Проверяет обновление и сохранение блюда.
     */
    @Test
    void updateDishInfoShouldUpdateAndSaveDish() {
        DishUpdateRequestDto request = new DishUpdateRequestDto(UPDATED_COMPOSITION, UPDATED_COOKING_TIME);
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        DishResponseDto expected = new DishResponseDto(1L, SOUP_BALANCE, SOUP_NAME, UPDATED_COMPOSITION, UPDATED_COOKING_TIME);
        when(repository.findById(1L)).thenReturn(dish);
        when(mapper.toDto(dish)).thenReturn(expected);

        DishResponseDto response = service.updateDishInfo(1L, request);

        assertEquals(expected, response);
        verify(mapper).updateEntity(dish, request);
        verify(repository).update(dish);
    }

    /**
     * Проверяет ошибку при отсутствии блюда.
     */
    @Test
    void updateDishInfoShouldThrowWhenDishNotFound() {
        DishUpdateRequestDto request = new DishUpdateRequestDto(UPDATED_COMPOSITION, UPDATED_COOKING_TIME);
        when(repository.findById(1L)).thenReturn(null);

        assertThrows(DishNotFoundException.class, () -> service.updateDishInfo(1L, request));

        verifyNoInteractions(mapper);
        verify(repository, never()).update(any(Dish.class));
    }

    /**
     * Проверяет удаление существующего блюда.
     */
    @Test
    void deleteShouldRemoveExistingDish() {
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findById(1L)).thenReturn(dish);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    /**
     * Проверяет ошибку при отсутствии блюда.
     */
    @Test
    void deleteShouldThrowWhenDishNotFound() {
        when(repository.findById(1L)).thenReturn(null);

        assertThrows(DishNotFoundException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
    }

    /**
     * Проверяет остатки всех блюд заказа без их списания.
     */
    @Test
    void checkOrderShouldReturnTrueWhenAllDishesHaveEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, 2L),
                new DishCheckRequestDto(SALAD_NAME, REQUESTED_PORTIONS)
        ));
        Dish soup = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        Dish salad = new Dish(2L, SALAD_BALANCE, SALAD_NAME, "Огурцы, помидоры", SALAD_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME, SALAD_NAME)))
                .thenReturn(List.of(soup, salad));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
        assertEquals(SOUP_BALANCE, soup.getBalance());
        assertEquals(SALAD_BALANCE, salad.getBalance());
        verify(repository, never()).update(any(Dish.class));
    }

    /**
     * Проверяет приготовление при точном совпадении остатка и количества.
     */
    @Test
    void checkOrderShouldReturnTrueWhenBalanceEqualsQuantity() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto(SOUP_NAME, SOUP_BALANCE))
        );
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
    }

    /**
     * Проверяет отказ при нехватке одного из блюд.
     */
    @Test
    void checkOrderShouldReturnFalseWhenOneDishHasNotEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, 2L),
                new DishCheckRequestDto(SALAD_NAME, REQUESTED_PORTIONS)
        ));
        Dish soup = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        Dish salad = new Dish(2L, 1L, SALAD_NAME, "Огурцы, помидоры", SALAD_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME, SALAD_NAME)))
                .thenReturn(List.of(soup, salad));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    /**
     * Проверяет отказ при отсутствии блюда.
     */
    @Test
    void checkOrderShouldReturnFalseWhenDishNotFound() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto(SOUP_NAME, 2L))
        );
        when(repository.findByShortNameIn(Set.of(SOUP_NAME))).thenReturn(List.of());

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    /**
     * Проверяет отказ, если найдены не все блюда.
     */
    @Test
    void checkOrderShouldReturnFalseWhenOnlySomeDishesFound() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, 2L),
                new DishCheckRequestDto(SALAD_NAME, 1L)
        ));
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME, SALAD_NAME)))
                .thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    /**
     * Проверяет суммирование порций повторяющегося блюда.
     */
    @Test
    void checkOrderShouldSumQuantitiesWhenDishAppearsSeveralTimes() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, REQUESTED_PORTIONS),
                new DishCheckRequestDto(SOUP_NAME, REQUESTED_PORTIONS)
        ));
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertFalse(response.canPrepare());
    }

    /**
     * Проверяет достаточный остаток для повторяющегося блюда.
     */
    @Test
    void checkOrderShouldReturnTrueWhenRepeatedDishHasEnoughPortions() {
        KitchenCheckRequestDto request = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, 2L),
                new DishCheckRequestDto(SOUP_NAME, REQUESTED_PORTIONS)
        ));
        Dish dish = new Dish(1L, SOUP_BALANCE, SOUP_NAME, SOUP_COMPOSITION, SOUP_COOKING_TIME);
        when(repository.findByShortNameIn(Set.of(SOUP_NAME))).thenReturn(List.of(dish));

        KitchenCheckResponseDto response = service.checkOrder(request);

        assertTrue(response.canPrepare());
        verify(repository).findByShortNameIn(Set.of(SOUP_NAME));
    }
}
