package ru.liga.restaurant.waiter.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.liga.restaurant.waiter.entity.Menu;
import ru.liga.restaurant.waiter.entity.OrderPosition;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import ru.liga.restaurant.waiter.entity.WaiterAccount;
import ru.liga.restaurant.waiter.entity.WaiterOrder;
import ru.liga.restaurant.waiter.repository.MenuRepository;
import ru.liga.restaurant.waiter.repository.OrderPositionRepository;
import ru.liga.restaurant.waiter.repository.WaiterAccountRepository;
import ru.liga.restaurant.waiter.repository.WaiterOrderRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционный тест фильтрации и пагинации заказов.
 */
@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@AutoConfigureMockMvc
@Testcontainers
class OrderControllerIntegrationTest {

    private static final int READY_ORDER_COUNT = 3;
    private static final long THIRD_ORDER_PORTIONS = 3L;
    private static final long NEW_ORDER_PORTIONS = 4L;

    @Container
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WaiterAccountRepository waiterAccountRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private WaiterOrderRepository waiterOrderRepository;

    @Autowired
    private OrderPositionRepository orderPositionRepository;

    /**
     * Передаёт Spring настройки тестовой базы данных.
     *
     * @param registry настройки тестового окружения
     */
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    /**
     * Проверяет фильтр до пагинации и позиции заказов на двух страницах.
     */
    @Test
    @Transactional
    void shouldFilterByStatusAndPaginate() throws Exception {
        WaiterAccount waiterAccount = new WaiterAccount();
        waiterAccount.setName("Иван");
        waiterAccount.setEmploymentDate(OffsetDateTime.now());
        waiterAccount = waiterAccountRepository.save(waiterAccount);

        Menu menu = new Menu();
        menu.setDishName("Борщ");
        menu.setCost(new BigDecimal("250"));
        menu = menuRepository.save(menu);

        WaiterOrder firstReady = new WaiterOrder();
        firstReady.setStatus(OrderStatus.READY);
        firstReady.setCreateDttm(OffsetDateTime.now());
        firstReady.setWaiter(waiterAccount);
        firstReady.setTableNo("A1");
        firstReady = waiterOrderRepository.save(firstReady);

        WaiterOrder newOrder = new WaiterOrder();
        newOrder.setStatus(OrderStatus.NEW);
        newOrder.setCreateDttm(OffsetDateTime.now());
        newOrder.setWaiter(waiterAccount);
        newOrder.setTableNo("B1");
        newOrder = waiterOrderRepository.save(newOrder);

        WaiterOrder secondReady = new WaiterOrder();
        secondReady.setStatus(OrderStatus.READY);
        secondReady.setCreateDttm(OffsetDateTime.now());
        secondReady.setWaiter(waiterAccount);
        secondReady.setTableNo("A2");
        secondReady = waiterOrderRepository.save(secondReady);

        WaiterOrder thirdReady = new WaiterOrder();
        thirdReady.setStatus(OrderStatus.READY);
        thirdReady.setCreateDttm(OffsetDateTime.now());
        thirdReady.setWaiter(waiterAccount);
        thirdReady.setTableNo("A3");
        thirdReady = waiterOrderRepository.save(thirdReady);

        OrderPosition firstPosition = new OrderPosition();
        firstPosition.setOrder(firstReady);
        firstPosition.setMenu(menu);
        firstPosition.setDishNum(1L);
        orderPositionRepository.save(firstPosition);

        OrderPosition secondPosition = new OrderPosition();
        secondPosition.setOrder(secondReady);
        secondPosition.setMenu(menu);
        secondPosition.setDishNum(2L);
        orderPositionRepository.save(secondPosition);

        OrderPosition thirdPosition = new OrderPosition();
        thirdPosition.setOrder(thirdReady);
        thirdPosition.setMenu(menu);
        thirdPosition.setDishNum(THIRD_ORDER_PORTIONS);
        orderPositionRepository.save(thirdPosition);

        OrderPosition newOrderPosition = new OrderPosition();
        newOrderPosition.setOrder(newOrder);
        newOrderPosition.setMenu(menu);
        newOrderPosition.setDishNum(NEW_ORDER_PORTIONS);
        orderPositionRepository.save(newOrderPosition);

        mockMvc.perform(get("/api/v1/orders")
                        .param("status", OrderStatus.READY.name())
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(READY_ORDER_COUNT))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].id").value(firstReady.getId()))
                .andExpect(jsonPath("$.content[1].id").value(secondReady.getId()))
                .andExpect(jsonPath("$.content[0].status").value(OrderStatus.READY.name()))
                .andExpect(jsonPath("$.content[1].status").value(OrderStatus.READY.name()))
                .andExpect(jsonPath("$.content[0].positions.length()").value(1))
                .andExpect(jsonPath("$.content[1].positions.length()").value(1))
                .andExpect(jsonPath("$.content[0].positions[0].dishNum").value(1))
                .andExpect(jsonPath("$.content[1].positions[0].dishNum").value(2));

        mockMvc.perform(get("/api/v1/orders")
                        .param("status", OrderStatus.READY.name())
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(READY_ORDER_COUNT))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].id").value(thirdReady.getId()))
                .andExpect(jsonPath("$.content[0].status").value(OrderStatus.READY.name()))
                .andExpect(jsonPath("$.content[0].positions.length()").value(1))
                .andExpect(jsonPath("$.content[0].positions[0].dishNum").value(THIRD_ORDER_PORTIONS));
    }
}
