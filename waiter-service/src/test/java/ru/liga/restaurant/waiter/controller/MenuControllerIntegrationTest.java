package ru.liga.restaurant.waiter.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционный тест API меню.
 */
@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@Testcontainers
@AutoConfigureMockMvc
class MenuControllerIntegrationTest {

    private static final int MENU_COST = 250;
    private static final String MENU_PATH = "/api/v1/menu";
    private static final String MENU_BY_ID_PATH = MENU_PATH + "/{id}";
    private static final String DISH_NAME_PATH = "$.dishName";
    private static final String COST_PATH = "$.cost";
    private static final String MESSAGE_PATH = "$.message";
    private static final String STATUS_PATH = "$.status";

    @Container
    private static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
     * Проверяет создание позиции меню и получение по ID.
     */
    @Test
    void shouldCreateMenuAndReturnItById() throws Exception {
        String request = """
                {
                    "dishName": "Борщ",
                    "cost": 250
                }
                """;

        String response = mockMvc.perform(post(MENU_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath(DISH_NAME_PATH).value("Борщ"))
                .andExpect(jsonPath(COST_PATH).value(MENU_COST))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get(MENU_BY_ID_PATH, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath(DISH_NAME_PATH).value("Борщ"))
                .andExpect(jsonPath(COST_PATH).value(MENU_COST));
    }

    /**
     * Проверяет понятные ошибки для пустого названия и отрицательной цены.
     */
    @Test
    void shouldRejectBlankNameAndNegativeCost() throws Exception {
        mockMvc.perform(post(MENU_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dishName": "   ", "cost": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(STATUS_PATH).value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("Название блюда не должно быть пустым")))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("Цена блюда не может быть отрицательной")));
    }

    /**
     * Проверяет ответ при запросе отсутствующей позиции меню.
     */
    @Test
    void shouldReturnNotFoundForMissingMenu() throws Exception {
        mockMvc.perform(get(MENU_BY_ID_PATH, Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(STATUS_PATH).value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("не найдена")));
    }
}
