package ru.liga.restaurant.waiter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.waiter.dto.request.MenuRequestDto;
import ru.liga.restaurant.waiter.dto.response.MenuResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.exception.MenuInUseException;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.mapper.MenuMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;


/**
 * Создание, получение и изменение позиций меню.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MenuService {

    private final MenuMapper mapper;

    private final MenuRepository repository;
    private final OrderPositionRepository orderPositionRepository;

    /**
     * Возвращает позицию меню по ID.
     */
    @Transactional(readOnly = true)
    public MenuResponseDto getById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new MenuNotFoundException(id));
    }

    /**
     * Создаёт позицию меню.
     */
    @Transactional
    public MenuResponseDto create(MenuRequestDto requestDto) {
        Menu menu = repository.save(mapper.toEntity(requestDto));
        log.info("Позиция меню создана: menuId = {}, dishName = {}", menu.getId(), menu.getDishName());
        return mapper.toDto(menu);
    }

    /**
     * Обновляет позицию меню.
     */
    @Transactional
    public MenuResponseDto update(Long id, MenuRequestDto requestDto) {
        Menu menu = repository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException(id));

        mapper.updateEntity(menu, requestDto);
        Menu savedMenu = repository.save(menu);
        log.info("Позиция меню обновлена: menuId = {}, menuDishName = {}, menuCost = {}", savedMenu.getId(),
                savedMenu.getDishName(), savedMenu.getCost());
        return mapper.toDto(savedMenu);
    }

    /**
     * Удаляет позицию меню, если она не используется в заказах.
     */
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new MenuNotFoundException(id);
        }
        if (orderPositionRepository.existsByMenuId(id)) {
            log.warn("Попытка удалить позицию из меню с id = {}, которая используется в заказе", id);
            throw new MenuInUseException(id);
        }
        repository.deleteById(id);
        log.info("Позиция меню с id = {} удалена", id);
    }

    /**
     * Возвращает страницу меню.
     */
    @Transactional(readOnly = true)
    public PageResponseDto<MenuResponseDto> getAll(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException(
                    "Номер страницы не может быть отрицательным, "
                    + "а размер страницы должен быть больше нуля"
            );
        }

        PageRequest pageable = PageRequest.of(
                page, size, Sort.by("id").ascending()
        );

        Page<MenuResponseDto> result = repository.findAll(pageable)
                .map(mapper::toDto);

        return new PageResponseDto<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
