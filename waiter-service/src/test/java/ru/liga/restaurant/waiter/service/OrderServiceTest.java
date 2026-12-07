package ru.liga.restaurant.waiter.service;

import feign.FeignException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;
import ru.liga.restaurant.waiter.client.KitchenClient;
import ru.liga.restaurant.waiter.dto.request.DishCheckRequestDto;
import ru.liga.restaurant.waiter.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.waiter.dto.request.OrderPositionRequestDto;
import ru.liga.restaurant.waiter.dto.request.UpdateOrderStatusRequestDto;
import ru.liga.restaurant.waiter.dto.request.WaiterOrderRequestDto;
import ru.liga.restaurant.waiter.dto.response.KitchenCheckResponseDto;
import ru.liga.restaurant.waiter.dto.response.OrderPositionResponseDto;
import ru.liga.restaurant.waiter.dto.response.OrderStatusResponseDto;
import ru.liga.restaurant.waiter.dto.response.PageResponseDto;
import ru.liga.restaurant.waiter.dto.response.WaiterOrderResponseDto;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.entity.WaiterAccount;
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;
import ru.liga.restaurant.waiter.repository.WaiterAccountRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit-тесты сервиса заказов.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-12-01T10:00:00+03:00");
    private static final String ID_PROPERTY = "id";
    private static final String TABLE_NO = "A1";
    private static final String SOUP_NAME = "Борщ";
    private static final BigDecimal SOUP_COST = new BigDecimal("250");
    private static final long WAITER_ID = 7L;
    private static final long SAVED_ORDER_ID = 50L;
    private static final long SOUP_MENU_ID = 100L;
    private static final long SALAD_MENU_ID = 200L;
    private static final long THIRD_MENU_ID = 300L;
    private static final long FIRST_POSITION_ID = 10L;
    private static final long SECOND_POSITION_ID = 11L;
    private static final long THIRD_POSITION_ID = 12L;
    private static final long THIRD_SAVED_POSITION_ID = 3L;
    private static final long ADDITIONAL_PORTIONS = 3L;
    private static final long TOTAL_ORDERS = 5L;
    private static final long MATCHING_ORDER_COUNT = 3L;
    private static final int TOTAL_PAGES = 3;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int OUT_OF_RANGE_PAGE = 10;

    @Mock
    private WaiterOrderMapper waiterOrderMapper;

    @Mock
    private OrderPositionMapper orderPositionMapper;

    @Mock
    private OrderPositionRepository orderPositionRepository;

    @Mock
    private WaiterOrderRepository waiterOrderRepository;

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private KitchenClient kitchenClient;

    @Mock
    private WaiterAccountRepository waiterAccountRepository;

    @Spy
    private SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private OrderService service;

    /**
     * Проверяет получение заказа вместе с позициями.
     */
    @Test
    void getByIdShouldReturnOrderWithPositions() {
        WaiterOrder order = order(1L, OrderStatus.NEW);
        OrderPosition position = position(FIRST_POSITION_ID, 2L, SOUP_MENU_ID, 1L);
        List<OrderPosition> positions = List.of(position);
        WaiterOrderResponseDto expected = response(order,
                List.of(new OrderPositionResponseDto(FIRST_POSITION_ID, SOUP_MENU_ID, 2L)));
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderPositionRepository.findByOrderId(1L)).thenReturn(positions);
        when(waiterOrderMapper.toDto(order, positions)).thenReturn(expected);

        WaiterOrderResponseDto result = service.getById(1L);

        assertEquals(expected, result);
    }

    /**
     * Проверяет ошибку при отсутствии заказа.
     */
    @Test
    void getByIdShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.getById(1L));

        verifyNoInteractions(orderPositionRepository, waiterOrderMapper);
    }

    /**
     * Проверяет получение текущего статуса заказа.
     */
    @Test
    void getOrderStatusShouldReturnCurrentStatus() {
        WaiterOrder order = order(1L, OrderStatus.READY);
        OrderStatusResponseDto expected = new OrderStatusResponseDto(1L, OrderStatus.READY);
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(waiterOrderMapper.toStatusDto(order)).thenReturn(expected);

        OrderStatusResponseDto result = service.getOrderStatus(1L);

        assertEquals(expected, result);
    }

    /**
     * Проверяет ошибку при отсутствии заказа.
     */
    @Test
    void getOrderStatusShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.getOrderStatus(1L));

        verifyNoInteractions(waiterOrderMapper);
    }

    /**
     * Проверяет изменение и сохранение статуса заказа.
     */
    @Test
    void updateOrderStatusShouldChangeAndSaveStatus() {
        WaiterOrder order = order(1L, OrderStatus.NEW);
        UpdateOrderStatusRequestDto request = new UpdateOrderStatusRequestDto(OrderStatus.READY);
        OrderStatusResponseDto expected = new OrderStatusResponseDto(1L, OrderStatus.READY);
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(waiterOrderMapper.toStatusDto(order)).thenReturn(expected);

        OrderStatusResponseDto result = service.updateOrderStatus(1L, request);

        assertEquals(OrderStatus.READY, order.getStatus());
        assertEquals(expected, result);
        verify(waiterOrderRepository).save(order);
    }

    /**
     * Проверяет ошибку при отсутствии заказа.
     */
    @Test
    void updateOrderStatusShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());
        UpdateOrderStatusRequestDto request = new UpdateOrderStatusRequestDto(OrderStatus.READY);

        assertThrows(OrderNotFoundException.class, () -> service.updateOrderStatus(1L, request));

        verify(waiterOrderRepository, never()).save(any());
        verifyNoInteractions(waiterOrderMapper);
    }

    /**
     * Проверяет распределение позиций между заказами страницы.
     */
    @Test
    void getAllShouldGroupPositionsForSelectedOrders() {
        WaiterOrder first = order(1L, OrderStatus.NEW);
        WaiterOrder second = order(2L, OrderStatus.READY);
        OrderPosition firstPosition = position(FIRST_POSITION_ID, 2L, SOUP_MENU_ID, 1L);
        OrderPosition secondPosition = position(SECOND_POSITION_ID, 1L, SALAD_MENU_ID, 2L);
        OrderPosition thirdPosition = position(THIRD_POSITION_ID, ADDITIONAL_PORTIONS, THIRD_MENU_ID, 1L);
        WaiterOrderResponseDto firstDto = response(first, List.of(
                new OrderPositionResponseDto(FIRST_POSITION_ID, SOUP_MENU_ID, 2L),
                new OrderPositionResponseDto(THIRD_POSITION_ID, THIRD_MENU_ID, ADDITIONAL_PORTIONS)));
        WaiterOrderResponseDto secondDto = response(second,
                List.of(new OrderPositionResponseDto(SECOND_POSITION_ID, SALAD_MENU_ID, 1L)));
        PageRequest pageable = PageRequest.of(1, 2, Sort.by(ID_PROPERTY).ascending());
        when(waiterOrderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(first, second), pageable, TOTAL_ORDERS));
        when(orderPositionRepository.findByOrderIdIn(List.of(1L, 2L)))
                .thenReturn(List.of(firstPosition, secondPosition, thirdPosition));
        when(waiterOrderMapper.toDto(first, List.of(firstPosition, thirdPosition))).thenReturn(firstDto);
        when(waiterOrderMapper.toDto(second, List.of(secondPosition))).thenReturn(secondDto);

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(1, 2);

        assertEquals(List.of(firstDto, secondDto), result.content());
        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(TOTAL_ORDERS, result.totalElements());
        assertEquals(TOTAL_PAGES, result.totalPages());
        verify(orderPositionRepository).findByOrderIdIn(List.of(1L, 2L));
        verify(orderPositionRepository, never()).findByOrderId(any());
    }

    /**
     * Проверяет получение заказа без позиций.
     */
    @Test
    void getAllShouldHandleOrderWithoutPositions() {
        WaiterOrder order = order(1L, OrderStatus.NEW);
        WaiterOrderResponseDto expected = response(order, List.of());
        PageRequest pageable = PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(ID_PROPERTY).ascending());
        when(waiterOrderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(order), pageable, 1L));
        when(orderPositionRepository.findByOrderIdIn(List.of(1L))).thenReturn(List.of());
        when(waiterOrderMapper.toDto(order, List.of())).thenReturn(expected);

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(0, DEFAULT_PAGE_SIZE);

        assertEquals(List.of(expected), result.content());
        assertEquals(1, result.totalPages());
    }

    /**
     * Проверяет пустую страницу при отсутствии записей.
     */
    @Test
    void getAllShouldReturnEmptyPageWhenStorageIsEmpty() {
        PageRequest pageable = PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(ID_PROPERTY).ascending());
        when(waiterOrderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0L));

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(0, DEFAULT_PAGE_SIZE);

        assertEquals(List.of(), result.content());
        assertEquals(0L, result.totalElements());
        assertEquals(0, result.totalPages());
        verifyNoInteractions(waiterOrderMapper, orderPositionRepository);
    }

    /**
     * Проверяет общее количество записей для страницы за пределами списка.
     */
    @Test
    void getAllShouldKeepTotalsWhenPageIsOutOfRange() {
        PageRequest pageable = PageRequest.of(OUT_OF_RANGE_PAGE, 2, Sort.by(ID_PROPERTY).ascending());
        when(waiterOrderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, TOTAL_ORDERS));

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(OUT_OF_RANGE_PAGE, 2);

        assertEquals(List.of(), result.content());
        assertEquals(TOTAL_ORDERS, result.totalElements());
        assertEquals(TOTAL_PAGES, result.totalPages());
    }

    /**
     * Проверяет получение страницы и количества заказов нужного статуса.
     */
    @Test
    void getByStatusShouldUseFilteredPageAndCount() {
        WaiterOrder order = order(1L, OrderStatus.READY);
        WaiterOrderResponseDto expected = response(order, List.of());
        PageRequest pageable = PageRequest.of(1, 2, Sort.by(ID_PROPERTY).ascending());
        when(waiterOrderRepository.findByStatus(OrderStatus.READY, pageable))
                .thenReturn(new PageImpl<>(List.of(order), pageable, MATCHING_ORDER_COUNT));
        when(orderPositionRepository.findByOrderIdIn(List.of(1L))).thenReturn(List.of());
        when(waiterOrderMapper.toDto(order, List.of())).thenReturn(expected);

        PageResponseDto<WaiterOrderResponseDto> result = service.getByStatus(OrderStatus.READY, 1, 2);

        assertEquals(List.of(expected), result.content());
        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(MATCHING_ORDER_COUNT, result.totalElements());
        assertEquals(2, result.totalPages());
        verify(waiterOrderRepository, never()).findAll(any(PageRequest.class));
        verify(waiterOrderRepository, never()).count();
    }

    /**
     * Проверяет запрет отрицательного номера страницы.
     */
    @Test
    void getAllShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(-1, DEFAULT_PAGE_SIZE));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    /**
     * Проверяет запрет нулевого и отрицательного размера страницы.
     */
    @Test
    void getAllShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, -1));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    /**
     * Проверяет запрет отрицательного номера страницы.
     */
    @Test
    void getByStatusShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, -1, DEFAULT_PAGE_SIZE));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    /**
     * Проверяет запрет нулевого и отрицательного размера страницы.
     */
    @Test
    void getByStatusShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, 0, -1));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    /**
     * Проверяет связи, передачу блюд кухне и счётчик при подтверждении или откате транзакции.
     *
     * @param commit подтверждается ли транзакция
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void createShouldCountSavedOrderOnlyAfterCommit(boolean commit) {
        OrderPositionRequestDto first = new OrderPositionRequestDto(SOUP_MENU_ID, 2L);
        OrderPositionRequestDto second = new OrderPositionRequestDto(SALAD_MENU_ID, 1L);
        OrderPositionRequestDto third = new OrderPositionRequestDto(SOUP_MENU_ID, ADDITIONAL_PORTIONS);
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(WAITER_ID, TABLE_NO, List.of(first, second, third));
        Menu soup = new Menu(SOUP_MENU_ID, SOUP_NAME, SOUP_COST);
        Menu salad = new Menu(SALAD_MENU_ID, "Салат", new BigDecimal("200"));
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto(SOUP_NAME, 2L),
                new DishCheckRequestDto("Салат", 1L),
                new DishCheckRequestDto(SOUP_NAME, ADDITIONAL_PORTIONS)));
        WaiterOrder order = new WaiterOrder(null, null, null, null, TABLE_NO);
        WaiterOrder savedOrder = new WaiterOrder(SAVED_ORDER_ID, OrderStatus.NEW,
                CREATED_AT, waiter(), TABLE_NO);
        OrderPosition firstPosition = position(null, 2L, SOUP_MENU_ID, SAVED_ORDER_ID);
        OrderPosition secondPosition = position(null, 1L, SALAD_MENU_ID, SAVED_ORDER_ID);
        OrderPosition thirdPosition = position(null, ADDITIONAL_PORTIONS, SOUP_MENU_ID, SAVED_ORDER_ID);
        List<OrderPosition> positions = List.of(firstPosition, secondPosition, thirdPosition);
        List<OrderPosition> savedPositions = List.of(
                position(1L, 2L, SOUP_MENU_ID, SAVED_ORDER_ID),
                position(2L, 1L, SALAD_MENU_ID, SAVED_ORDER_ID),
                position(THIRD_SAVED_POSITION_ID, ADDITIONAL_PORTIONS, SOUP_MENU_ID, SAVED_ORDER_ID));
        WaiterOrderResponseDto expected = response(savedOrder, List.of(
                new OrderPositionResponseDto(1L, SOUP_MENU_ID, 2L),
                new OrderPositionResponseDto(2L, SALAD_MENU_ID, 1L),
                new OrderPositionResponseDto(THIRD_SAVED_POSITION_ID, SOUP_MENU_ID, ADDITIONAL_PORTIONS)));
        when(waiterAccountRepository.findById(WAITER_ID)).thenReturn(Optional.of(waiter()));
        when(menuRepository.findAllById(List.of(SOUP_MENU_ID, SALAD_MENU_ID))).thenReturn(List.of(salad, soup));
        when(kitchenClient.checkOrder(kitchenRequest)).thenReturn(new KitchenCheckResponseDto(true));
        when(waiterOrderMapper.toEntity(request)).thenReturn(order);
        when(waiterOrderRepository.save(order)).thenReturn(savedOrder);
        when(orderPositionMapper.toEntity(first)).thenReturn(firstPosition);
        when(orderPositionMapper.toEntity(second)).thenReturn(secondPosition);
        when(orderPositionMapper.toEntity(third)).thenReturn(thirdPosition);
        when(orderPositionRepository.saveAll(positions)).thenReturn(savedPositions);
        when(waiterOrderMapper.toDto(savedOrder, savedPositions)).thenReturn(expected);

        WaiterOrderResponseDto result;
        TransactionSynchronizationManager.initSynchronization();
        try {
            result = service.create(request);
            verifyNoInteractions(meterRegistry);
            if (commit) {
                TransactionSynchronizationUtils.triggerAfterCommit();
                assertEquals(1.0, meterRegistry.get("restaurant.orders.successful").counter().count());
            } else {
                TransactionSynchronizationUtils.triggerAfterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
                verifyNoInteractions(meterRegistry);
            }
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
        assertEquals(expected, result);
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNotNull(order.getCreateDttm());
        assertEquals(WAITER_ID, order.getWaiter().getId());
        assertSame(soup, firstPosition.getMenu());
        assertSame(salad, secondPosition.getMenu());
        assertSame(soup, thirdPosition.getMenu());
        positions.forEach(position -> assertSame(savedOrder, position.getOrder()));
        verify(kitchenClient).checkOrder(kitchenRequest);
        verify(menuRepository).findAllById(List.of(SOUP_MENU_ID, SALAD_MENU_ID));
        verify(menuRepository, never()).findById(any());
        verify(orderPositionRepository).saveAll(positions);
        verify(orderPositionRepository, never()).save(any());
    }

    /**
     * Проверяет ошибку при отсутствии позиции меню.
     */
    @Test
    void createShouldThrowWhenMenuNotFound() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(WAITER_ID, TABLE_NO, List.of(
                new OrderPositionRequestDto(SOUP_MENU_ID, 2L),
                new OrderPositionRequestDto(SALAD_MENU_ID, 1L)));
        Menu menu = new Menu(SOUP_MENU_ID, SOUP_NAME, SOUP_COST);
        when(waiterAccountRepository.findById(WAITER_ID)).thenReturn(Optional.of(waiter()));
        when(menuRepository.findAllById(List.of(SOUP_MENU_ID, SALAD_MENU_ID))).thenReturn(List.of(menu));

        assertThrows(MenuNotFoundException.class, () -> service.create(request));

        verifyNoInteractions(meterRegistry);
        verifyNoInteractions(kitchenClient, waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    /**
     * Проверяет, что при отказе кухни заказ не сохраняется.
     */
    @Test
    void createShouldNotSaveOrderWhenKitchenRefuses() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(WAITER_ID, TABLE_NO,
                List.of(new OrderPositionRequestDto(SOUP_MENU_ID, 2L)));
        Menu menu = new Menu(SOUP_MENU_ID, SOUP_NAME, SOUP_COST);
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto(SOUP_NAME, 2L)));
        when(waiterAccountRepository.findById(WAITER_ID)).thenReturn(Optional.of(waiter()));
        when(menuRepository.findAllById(List.of(SOUP_MENU_ID))).thenReturn(List.of(menu));
        when(kitchenClient.checkOrder(kitchenRequest)).thenReturn(new KitchenCheckResponseDto(false));

        assertThrows(IllegalArgumentException.class, () -> service.create(request));

        verifyNoInteractions(meterRegistry);
        verifyNoInteractions(waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    /**
     * Проверяет, что при ошибке вызова кухни заказ не сохраняется.
     */
    @Test
    void createShouldNotSaveOrderWhenKitchenCallFails() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(WAITER_ID, TABLE_NO,
                List.of(new OrderPositionRequestDto(SOUP_MENU_ID, 2L)));
        Menu menu = new Menu(SOUP_MENU_ID, SOUP_NAME, SOUP_COST);
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto(SOUP_NAME, 2L)));
        FeignException error = mock(FeignException.class);
        when(waiterAccountRepository.findById(WAITER_ID)).thenReturn(Optional.of(waiter()));
        when(menuRepository.findAllById(List.of(SOUP_MENU_ID))).thenReturn(List.of(menu));
        when(kitchenClient.checkOrder(kitchenRequest)).thenThrow(error);

        FeignException thrown = assertThrows(FeignException.class, () -> service.create(request));

        assertSame(error, thrown);
        verifyNoInteractions(meterRegistry);
        verifyNoInteractions(waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    /**
     * Проверяет отказ до вызова кухни и сохранения заказа при отсутствии официанта.
     */
    @Test
    void createShouldRejectMissingWaiter() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(WAITER_ID, TABLE_NO,
                List.of(new OrderPositionRequestDto(SOUP_MENU_ID, 1L)));
        when(menuRepository.findAllById(List.of(SOUP_MENU_ID))).thenReturn(List.of());
        when(waiterAccountRepository.findById(WAITER_ID)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.create(request));

        assertEquals("Официант с id = " + WAITER_ID + " не найден", error.getMessage());
        verifyNoInteractions(kitchenClient, waiterOrderRepository, orderPositionRepository, meterRegistry);
    }

    private WaiterAccount waiter() {
        return new WaiterAccount(WAITER_ID, "Иван", CREATED_AT);
    }

    private OrderPosition position(Long id, Long quantity, Long menuId, Long orderId) {
        Menu menu = new Menu(menuId, SOUP_NAME, SOUP_COST);
        return new OrderPosition(id, quantity, menu, order(orderId, OrderStatus.NEW));
    }

    private WaiterOrder order(Long id, OrderStatus status) {
        return new WaiterOrder(id, status,
                CREATED_AT, waiter(), TABLE_NO);
    }

    private WaiterOrderResponseDto response(WaiterOrder order, List<OrderPositionResponseDto> positions) {
        return new WaiterOrderResponseDto(order.getId(), order.getStatus(), order.getCreateDttm(),
                order.getWaiter().getId(), order.getTableNo(), positions);
    }
}
