package ru.liga.restaurant.waiter.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private MenuRepository repository;

    @Mock
    private OrderPositionRepository orderPositionRepository;

    @Mock
    private MenuMapper mapper;

    @InjectMocks
    private MenuService service;

    @Test
    void getByIdShouldReturnMenuWhenFound() {
        Menu menu = new Menu(1L, "Борщ", new BigDecimal("250"));
        MenuResponseDto expected = new MenuResponseDto(1L, "Борщ", new BigDecimal("250"));
        when(repository.findById(1L)).thenReturn(Optional.of(menu));
        when(mapper.toDto(menu)).thenReturn(expected);

        MenuResponseDto response = service.getById(1L);

        assertEquals(expected, response);
    }

    @Test
    void getByIdShouldThrowWhenMenuNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MenuNotFoundException.class, () -> service.getById(1L));

        verifyNoInteractions(mapper);
    }

    @Test
    void createShouldSaveMenuAndReturnResponse() {
        MenuRequestDto request = new MenuRequestDto("Борщ", new BigDecimal("250"));
        Menu menu = new Menu(null, "Борщ", new BigDecimal("250"));
        Menu savedMenu = new Menu(1L, "Борщ", new BigDecimal("250"));
        MenuResponseDto expected = new MenuResponseDto(1L, "Борщ", new BigDecimal("250"));
        when(mapper.toEntity(request)).thenReturn(menu);
        when(repository.save(menu)).thenReturn(savedMenu);
        when(mapper.toDto(savedMenu)).thenReturn(expected);

        MenuResponseDto response = service.create(request);

        assertEquals(expected, response);
        verify(repository).save(menu);
    }

    @Test
    void updateShouldUpdateAndSaveMenu() {
        MenuRequestDto request = new MenuRequestDto("Суп", new BigDecimal("300"));
        Menu menu = new Menu(1L, "Борщ", new BigDecimal("250"));
        Menu savedMenu = new Menu(1L, "Суп", new BigDecimal("300"));
        MenuResponseDto expected = new MenuResponseDto(1L, "Суп", new BigDecimal("300"));
        when(repository.findById(1L)).thenReturn(Optional.of(menu));
        when(repository.save(menu)).thenReturn(savedMenu);
        when(mapper.toDto(savedMenu)).thenReturn(expected);

        MenuResponseDto response = service.update(1L, request);

        assertEquals(expected, response);
        verify(mapper).updateEntity(menu, request);
        verify(repository).save(menu);
    }

    @Test
    void updateShouldThrowWhenMenuNotFound() {
        MenuRequestDto request = new MenuRequestDto("Суп", new BigDecimal("300"));
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MenuNotFoundException.class, () -> service.update(1L, request));

        verifyNoInteractions(mapper);
        verify(repository, never()).save(any(Menu.class));
    }

    @Test
    void deleteShouldRemoveUnusedMenu() {
        when(repository.existsById(1L)).thenReturn(true);
        when(orderPositionRepository.existsByMenuPositionId(1L)).thenReturn(false);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowWhenMenuNotFound() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(MenuNotFoundException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
        verifyNoInteractions(orderPositionRepository);
    }

    @Test
    void deleteShouldThrowWhenMenuIsUsedInOrder() {
        when(repository.existsById(1L)).thenReturn(true);
        when(orderPositionRepository.existsByMenuPositionId(1L)).thenReturn(true);

        assertThrows(MenuInUseException.class, () -> service.delete(1L));

        verify(repository, never()).deleteById(any());
    }

    @Test
    void getAllShouldReturnSelectedPageAndTotalCount() {
        Menu menu = new Menu(5L, "Борщ", new BigDecimal("250"));
        MenuResponseDto dto = new MenuResponseDto(5L, "Борщ", new BigDecimal("250"));
        when(repository.findAll(2, 2)).thenReturn(List.of(menu));
        when(repository.count()).thenReturn(5L);
        when(mapper.toDto(menu)).thenReturn(dto);

        PageResponseDto<MenuResponseDto> response = service.getAll(2, 2);

        assertEquals(List.of(dto), response.content());
        assertEquals(2, response.page());
        assertEquals(2, response.size());
        assertEquals(5L, response.totalElements());
        assertEquals(3, response.totalPages());
        verify(repository).findAll(2, 2);
    }

    @Test
    void getAllShouldReturnEmptyPageWhenStorageIsEmpty() {
        when(repository.findAll(0, 10)).thenReturn(List.of());
        when(repository.count()).thenReturn(0L);

        PageResponseDto<MenuResponseDto> response = service.getAll(0, 10);

        assertEquals(List.of(), response.content());
        assertEquals(0L, response.totalElements());
        assertEquals(0, response.totalPages());
        verifyNoInteractions(mapper);
    }

    @Test
    void getAllShouldKeepTotalsWhenPageIsOutOfRange() {
        when(repository.findAll(10, 2)).thenReturn(List.of());
        when(repository.count()).thenReturn(5L);

        PageResponseDto<MenuResponseDto> response = service.getAll(10, 2);

        assertEquals(List.of(), response.content());
        assertEquals(5L, response.totalElements());
        assertEquals(3, response.totalPages());
    }

    @Test
    void getAllShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(-1, 10));

        verifyNoInteractions(repository, mapper);
    }

    @Test
    void getAllShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, -1));

        verifyNoInteractions(repository, mapper);
    }
}
