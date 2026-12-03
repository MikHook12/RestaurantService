package ru.liga.restaurant.waiter.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.exception.MenuInUseException;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.mapper.MenuMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit-тесты сервиса меню.
 */
@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    private static final String ID_PROPERTY = "id";
    private static final String DISH_NAME = "Борщ";
    private static final String UPDATED_DISH_NAME = "Суп";
    private static final BigDecimal MENU_COST = new BigDecimal("250");
    private static final BigDecimal UPDATED_MENU_COST = new BigDecimal("300");
    private static final long LAST_MENU_ID = 5L;
    private static final long TOTAL_MENUS = 5L;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int OUT_OF_RANGE_PAGE = 10;
    private static final int TOTAL_PAGES = 3;

    @Mock
    private MenuRepository repository;

    @Mock
    private OrderPositionRepository orderPositionRepository;

    @Mock
    private MenuMapper mapper;

    @InjectMocks
    private MenuService service;

    /**
     * Проверяет получение существующей позиции меню.
     */
    @Test
    void getByIdShouldReturnMenuWhenFound() {
        Menu menu = new Menu(1L, DISH_NAME, MENU_COST);
        MenuResponseDto expected = new MenuResponseDto(1L, DISH_NAME, MENU_COST);
        when(repository.findById(1L)).thenReturn(Optional.of(menu));
        when(mapper.toDto(menu)).thenReturn(expected);

        MenuResponseDto response = service.getById(1L);

        assertEquals(expected, response);
    }

    /**
     * Проверяет ошибку при отсутствии позиции меню.
     */
    @Test
    void getByIdShouldThrowWhenMenuNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MenuNotFoundException.class, () -> service.getById(1L));

        verifyNoInteractions(mapper);
    }

    /**
     * Проверяет сохранение меню и возврат ответа.
     */
    @Test
    void createShouldSaveMenuAndReturnResponse() {
        MenuRequestDto request = new MenuRequestDto(DISH_NAME, MENU_COST);
        Menu menu = new Menu(null, DISH_NAME, MENU_COST);
        Menu savedMenu = new Menu(1L, DISH_NAME, MENU_COST);
        MenuResponseDto expected = new MenuResponseDto(1L, DISH_NAME, MENU_COST);
        when(mapper.toEntity(request)).thenReturn(menu);
        when(repository.save(menu)).thenReturn(savedMenu);
        when(mapper.toDto(savedMenu)).thenReturn(expected);

        MenuResponseDto response = service.create(request);

        assertEquals(expected, response);
        verify(repository).save(menu);
    }

    /**
     * Проверяет обновление и сохранение позиции меню.
     */
    @Test
    void updateShouldUpdateAndSaveMenu() {
        MenuRequestDto request = new MenuRequestDto(UPDATED_DISH_NAME, UPDATED_MENU_COST);
        Menu menu = new Menu(1L, DISH_NAME, MENU_COST);
        Menu savedMenu = new Menu(1L, UPDATED_DISH_NAME, UPDATED_MENU_COST);
        MenuResponseDto expected = new MenuResponseDto(1L, UPDATED_DISH_NAME, UPDATED_MENU_COST);
        when(repository.findById(1L)).thenReturn(Optional.of(menu));
        when(repository.save(menu)).thenReturn(savedMenu);
        when(mapper.toDto(savedMenu)).thenReturn(expected);

        MenuResponseDto response = service.update(1L, request);

        assertEquals(expected, response);
        verify(mapper).updateEntity(menu, request);
        verify(repository).save(menu);
    }

    /**
     * Проверяет ошибку при отсутствии позиции меню.
     */
    @Test
    void updateShouldThrowWhenMenuNotFound() {
        MenuRequestDto request = new MenuRequestDto(UPDATED_DISH_NAME, UPDATED_MENU_COST);
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MenuNotFoundException.class, () -> service.update(1L, request));

        verifyNoInteractions(mapper);
        verify(repository, never()).save(any(Menu.class));
    }

    /**
     * Проверяет удаление неиспользуемой позиции меню.
     */
    @Test
    void deleteShouldRemoveUnusedMenu() {
        when(repository.existsById(1L)).thenReturn(true);
        when(orderPositionRepository.existsByMenuId(1L)).thenReturn(false);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    /**
     * Проверяет ошибку при отсутствии позиции меню.
     */
    @Test
    void deleteShouldThrowWhenMenuNotFound() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(MenuNotFoundException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
        verifyNoInteractions(orderPositionRepository);
    }

    /**
     * Проверяет запрет удаления используемой позиции меню.
     */
    @Test
    void deleteShouldThrowWhenMenuIsUsedInOrder() {
        when(repository.existsById(1L)).thenReturn(true);
        when(orderPositionRepository.existsByMenuId(1L)).thenReturn(true);

        assertThrows(MenuInUseException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
    }

    /**
     * Проверяет выбранную страницу и общее количество записей.
     */
    @Test
    void getAllShouldReturnSelectedPageAndTotalCount() {
        Menu menu = new Menu(LAST_MENU_ID, DISH_NAME, MENU_COST);
        MenuResponseDto dto = new MenuResponseDto(LAST_MENU_ID, DISH_NAME, MENU_COST);
        PageRequest pageable = PageRequest.of(2, 2, Sort.by(ID_PROPERTY).ascending());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(menu), pageable, TOTAL_MENUS));
        when(mapper.toDto(menu)).thenReturn(dto);

        PageResponseDto<MenuResponseDto> response = service.getAll(2, 2);

        assertEquals(List.of(dto), response.content());
        assertEquals(2, response.page());
        assertEquals(2, response.size());
        assertEquals(TOTAL_MENUS, response.totalElements());
        assertEquals(TOTAL_PAGES, response.totalPages());
        verify(repository).findAll(pageable);
    }

    /**
     * Проверяет пустую страницу при отсутствии записей.
     */
    @Test
    void getAllShouldReturnEmptyPageWhenStorageIsEmpty() {
        PageRequest pageable = PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(ID_PROPERTY).ascending());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0L));

        PageResponseDto<MenuResponseDto> response = service.getAll(0, DEFAULT_PAGE_SIZE);

        assertEquals(List.of(), response.content());
        assertEquals(0L, response.totalElements());
        assertEquals(0, response.totalPages());
        verifyNoInteractions(mapper);
    }

    /**
     * Проверяет общее количество записей для страницы за пределами списка.
     */
    @Test
    void getAllShouldKeepTotalsWhenPageIsOutOfRange() {
        PageRequest pageable = PageRequest.of(OUT_OF_RANGE_PAGE, 2, Sort.by(ID_PROPERTY).ascending());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, TOTAL_MENUS));

        PageResponseDto<MenuResponseDto> response = service.getAll(OUT_OF_RANGE_PAGE, 2);

        assertEquals(List.of(), response.content());
        assertEquals(TOTAL_MENUS, response.totalElements());
        assertEquals(TOTAL_PAGES, response.totalPages());
    }

    /**
     * Проверяет запрет отрицательного номера страницы.
     */
    @Test
    void getAllShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(-1, DEFAULT_PAGE_SIZE));

        verifyNoInteractions(repository, mapper);
    }

    /**
     * Проверяет запрет нулевого и отрицательного размера страницы.
     */
    @Test
    void getAllShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, -1));

        verifyNoInteractions(repository, mapper);
    }
}
