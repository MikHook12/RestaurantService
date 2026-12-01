package ru.liga.restaurant.waiter.service;

import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import ru.liga.restaurant.waiter.exception.MenuNotFoundException;
import ru.liga.restaurant.waiter.exception.OrderNotFoundException;
import ru.liga.restaurant.waiter.mapper.OrderPositionMapper;
import ru.liga.restaurant.waiter.mapper.WaiterOrderMapper;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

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

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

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

    @InjectMocks
    private OrderService service;

    @Test
    void getByIdShouldReturnOrderWithPositions() {
        WaiterOrder order = order(1L, OrderStatus.NEW);
        OrderPosition position = new OrderPosition(10L, 2L, 100L, 1L);
        List<OrderPosition> positions = List.of(position);
        WaiterOrderResponseDto expected = response(order,
                List.of(new OrderPositionResponseDto(10L, 100L, 2L)));
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderPositionRepository.findByOrderId(1L)).thenReturn(positions);
        when(waiterOrderMapper.toDto(order, positions)).thenReturn(expected);

        WaiterOrderResponseDto result = service.getById(1L);

        assertEquals(expected, result);
    }

    @Test
    void getByIdShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.getById(1L));

        verifyNoInteractions(orderPositionRepository, waiterOrderMapper);
    }

    @Test
    void getOrderStatusShouldReturnCurrentStatus() {
        WaiterOrder order = order(1L, OrderStatus.READY);
        OrderStatusResponseDto expected = new OrderStatusResponseDto(1L, OrderStatus.READY);
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(waiterOrderMapper.toStatusDto(order)).thenReturn(expected);

        OrderStatusResponseDto result = service.getOrderStatus(1L);

        assertEquals(expected, result);
    }

    @Test
    void getOrderStatusShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.getOrderStatus(1L));

        verifyNoInteractions(waiterOrderMapper);
    }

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

    @Test
    void updateOrderStatusShouldThrowWhenOrderNotFound() {
        when(waiterOrderRepository.findById(1L)).thenReturn(Optional.empty());
        UpdateOrderStatusRequestDto request = new UpdateOrderStatusRequestDto(OrderStatus.READY);

        assertThrows(OrderNotFoundException.class, () -> service.updateOrderStatus(1L, request));

        verify(waiterOrderRepository, never()).save(any());
        verifyNoInteractions(waiterOrderMapper);
    }

    @Test
    void getAllShouldGroupPositionsForSelectedOrders() {
        WaiterOrder first = order(1L, OrderStatus.NEW);
        WaiterOrder second = order(2L, OrderStatus.READY);
        OrderPosition firstPosition = new OrderPosition(10L, 2L, 100L, 1L);
        OrderPosition secondPosition = new OrderPosition(11L, 1L, 200L, 2L);
        OrderPosition thirdPosition = new OrderPosition(12L, 3L, 300L, 1L);
        WaiterOrderResponseDto firstDto = response(first, List.of(
                new OrderPositionResponseDto(10L, 100L, 2L),
                new OrderPositionResponseDto(12L, 300L, 3L)));
        WaiterOrderResponseDto secondDto = response(second,
                List.of(new OrderPositionResponseDto(11L, 200L, 1L)));
        when(waiterOrderRepository.findAll(1, 2)).thenReturn(List.of(first, second));
        when(waiterOrderRepository.count()).thenReturn(5L);
        when(orderPositionRepository.findByOrderIdIn(List.of(1L, 2L)))
                .thenReturn(List.of(firstPosition, secondPosition, thirdPosition));
        when(waiterOrderMapper.toDto(first, List.of(firstPosition, thirdPosition))).thenReturn(firstDto);
        when(waiterOrderMapper.toDto(second, List.of(secondPosition))).thenReturn(secondDto);

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(1, 2);

        assertEquals(List.of(firstDto, secondDto), result.content());
        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(5L, result.totalElements());
        assertEquals(3, result.totalPages());
        verify(orderPositionRepository).findByOrderIdIn(List.of(1L, 2L));
        verify(orderPositionRepository, never()).findByOrderId(any());
    }

    @Test
    void getAllShouldHandleOrderWithoutPositions() {
        WaiterOrder order = order(1L, OrderStatus.NEW);
        WaiterOrderResponseDto expected = response(order, List.of());
        when(waiterOrderRepository.findAll(0, 10)).thenReturn(List.of(order));
        when(waiterOrderRepository.count()).thenReturn(1L);
        when(orderPositionRepository.findByOrderIdIn(List.of(1L))).thenReturn(List.of());
        when(waiterOrderMapper.toDto(order, List.of())).thenReturn(expected);

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(0, 10);

        assertEquals(List.of(expected), result.content());
        assertEquals(1, result.totalPages());
    }

    @Test
    void getAllShouldReturnEmptyPageWhenStorageIsEmpty() {
        when(waiterOrderRepository.findAll(0, 10)).thenReturn(List.of());
        when(waiterOrderRepository.count()).thenReturn(0L);
        when(orderPositionRepository.findByOrderIdIn(List.of())).thenReturn(List.of());

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(0, 10);

        assertEquals(List.of(), result.content());
        assertEquals(0L, result.totalElements());
        assertEquals(0, result.totalPages());
        verifyNoInteractions(waiterOrderMapper);
    }

    @Test
    void getAllShouldKeepTotalsWhenPageIsOutOfRange() {
        when(waiterOrderRepository.findAll(10, 2)).thenReturn(List.of());
        when(waiterOrderRepository.count()).thenReturn(5L);
        when(orderPositionRepository.findByOrderIdIn(List.of())).thenReturn(List.of());

        PageResponseDto<WaiterOrderResponseDto> result = service.getAll(10, 2);

        assertEquals(List.of(), result.content());
        assertEquals(5L, result.totalElements());
        assertEquals(3, result.totalPages());
    }

    @Test
    void getByStatusShouldUseFilteredPageAndCount() {
        WaiterOrder order = order(1L, OrderStatus.READY);
        WaiterOrderResponseDto expected = response(order, List.of());
        when(waiterOrderRepository.findByStatus(OrderStatus.READY, 1, 2)).thenReturn(List.of(order));
        when(waiterOrderRepository.countByStatus(OrderStatus.READY)).thenReturn(3L);
        when(orderPositionRepository.findByOrderIdIn(List.of(1L))).thenReturn(List.of());
        when(waiterOrderMapper.toDto(order, List.of())).thenReturn(expected);

        PageResponseDto<WaiterOrderResponseDto> result = service.getByStatus(OrderStatus.READY, 1, 2);

        assertEquals(List.of(expected), result.content());
        assertEquals(1, result.page());
        assertEquals(2, result.size());
        assertEquals(3L, result.totalElements());
        assertEquals(2, result.totalPages());
        verify(waiterOrderRepository, never()).findAll(1, 2);
        verify(waiterOrderRepository, never()).count();
    }

    @Test
    void getAllShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(-1, 10));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    @Test
    void getAllShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.getAll(0, -1));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    @Test
    void getByStatusShouldThrowWhenPageIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, -1, 10));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    @Test
    void getByStatusShouldThrowWhenSizeIsNotPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.getByStatus(OrderStatus.READY, 0, -1));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository, waiterOrderMapper);
    }

    @Test
    void createShouldSendDishNamesAndSaveAllPositions() {
        OrderPositionRequestDto first = new OrderPositionRequestDto(100L, 2L);
        OrderPositionRequestDto second = new OrderPositionRequestDto(200L, 1L);
        OrderPositionRequestDto third = new OrderPositionRequestDto(100L, 3L);
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(7L, "A1", List.of(first, second, third));
        Menu soup = new Menu(100L, "Борщ", new BigDecimal("250"));
        Menu salad = new Menu(200L, "Салат", new BigDecimal("200"));
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(List.of(
                new DishCheckRequestDto("Борщ", 2L),
                new DishCheckRequestDto("Салат", 1L),
                new DishCheckRequestDto("Борщ", 3L)));
        WaiterOrder order = new WaiterOrder(null, null, null, 7L, "A1");
        WaiterOrder savedOrder = new WaiterOrder(50L, OrderStatus.NEW,
                OffsetDateTime.parse("2026-12-01T10:00:00+03:00"), 7L, "A1");
        OrderPosition firstPosition = new OrderPosition(null, 2L, 100L, 50L);
        OrderPosition secondPosition = new OrderPosition(null, 1L, 200L, 50L);
        OrderPosition thirdPosition = new OrderPosition(null, 3L, 100L, 50L);
        List<OrderPosition> positions = List.of(firstPosition, secondPosition, thirdPosition);
        List<OrderPosition> savedPositions = List.of(
                new OrderPosition(1L, 2L, 100L, 50L),
                new OrderPosition(2L, 1L, 200L, 50L),
                new OrderPosition(3L, 3L, 100L, 50L));
        WaiterOrderResponseDto expected = response(savedOrder, List.of(
                new OrderPositionResponseDto(1L, 100L, 2L),
                new OrderPositionResponseDto(2L, 200L, 1L),
                new OrderPositionResponseDto(3L, 100L, 3L)));
        when(menuRepository.findAllById(List.of(100L, 200L))).thenReturn(List.of(salad, soup));
        when(kitchenClient.checkOrder(kitchenRequest)).thenReturn(new KitchenCheckResponseDto(true));
        when(waiterOrderMapper.toEntity(request)).thenReturn(order);
        when(waiterOrderRepository.save(order)).thenReturn(savedOrder);
        when(orderPositionMapper.toEntity(first, 50L)).thenReturn(firstPosition);
        when(orderPositionMapper.toEntity(second, 50L)).thenReturn(secondPosition);
        when(orderPositionMapper.toEntity(third, 50L)).thenReturn(thirdPosition);
        when(orderPositionRepository.saveAll(positions)).thenReturn(savedPositions);
        when(waiterOrderMapper.toDto(savedOrder, savedPositions)).thenReturn(expected);

        WaiterOrderResponseDto result = service.create(request);

        assertEquals(expected, result);
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNotNull(order.getCreateDttm());
        verify(kitchenClient).checkOrder(kitchenRequest);
        verify(menuRepository).findAllById(List.of(100L, 200L));
        verify(menuRepository, never()).findById(any());
        verify(orderPositionRepository).saveAll(positions);
        verify(orderPositionRepository, never()).save(any());
    }

    @Test
    void createShouldThrowWhenMenuNotFound() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(7L, "A1", List.of(
                new OrderPositionRequestDto(100L, 2L),
                new OrderPositionRequestDto(200L, 1L)));
        Menu menu = new Menu(100L, "Борщ", new BigDecimal("250"));
        when(menuRepository.findAllById(List.of(100L, 200L))).thenReturn(List.of(menu));

        assertThrows(MenuNotFoundException.class, () -> service.create(request));

        verifyNoInteractions(kitchenClient, waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    @Test
    void createShouldNotSaveOrderWhenKitchenRefuses() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(7L, "A1",
                List.of(new OrderPositionRequestDto(100L, 2L)));
        Menu menu = new Menu(100L, "Борщ", new BigDecimal("250"));
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto("Борщ", 2L)));
        when(menuRepository.findAllById(List.of(100L))).thenReturn(List.of(menu));
        when(kitchenClient.checkOrder(kitchenRequest)).thenReturn(new KitchenCheckResponseDto(false));

        assertThrows(IllegalArgumentException.class, () -> service.create(request));

        verifyNoInteractions(waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    @Test
    void createShouldNotSaveOrderWhenKitchenCallFails() {
        WaiterOrderRequestDto request = new WaiterOrderRequestDto(7L, "A1",
                List.of(new OrderPositionRequestDto(100L, 2L)));
        Menu menu = new Menu(100L, "Борщ", new BigDecimal("250"));
        KitchenCheckRequestDto kitchenRequest = new KitchenCheckRequestDto(
                List.of(new DishCheckRequestDto("Борщ", 2L)));
        FeignException error = mock(FeignException.class);
        when(menuRepository.findAllById(List.of(100L))).thenReturn(List.of(menu));
        when(kitchenClient.checkOrder(kitchenRequest)).thenThrow(error);

        FeignException thrown = assertThrows(FeignException.class, () -> service.create(request));

        assertSame(error, thrown);
        verifyNoInteractions(waiterOrderRepository, orderPositionRepository,
                waiterOrderMapper, orderPositionMapper);
    }

    private WaiterOrder order(Long id, OrderStatus status) {
        return new WaiterOrder(id, status,
                OffsetDateTime.parse("2026-12-01T10:00:00+03:00"), 7L, "A1");
    }

    private WaiterOrderResponseDto response(WaiterOrder order, List<OrderPositionResponseDto> positions) {
        return new WaiterOrderResponseDto(order.getId(), order.getStatus(), order.getCreateDttm(),
                order.getWaiterId(), order.getTableNo(), positions);
    }
}
