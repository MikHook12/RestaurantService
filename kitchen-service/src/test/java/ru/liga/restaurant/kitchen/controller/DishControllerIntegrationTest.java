package ru.liga.restaurant.kitchen.controller;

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
 * Интеграционный тест API блюд.
 */
@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class DishControllerIntegrationTest {

    private static final String MESSAGE_PATH = "$.message";
    private static final String DISH_PATH = "/api/v1/dishes";
    private static final int DISH_BALANCE = 5;
    private static final int COOKING_TIME = 20;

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
     * Проверяет создание блюда и получение по ID.
     */
    @Test
    void shouldCreateDishAndReturnItById() throws Exception {
        String request = """
                {
                    "balance": 5,
                    "shortName": "Борщ",
                    "dishComposition": "Свёкла, капуста",
                    "cookingTime": 20
                }
                """;

        String response = mockMvc.perform(post(DISH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(DISH_BALANCE))
                .andExpect(jsonPath("$.shortName").value("Борщ"))
                .andExpect(jsonPath("$.dishComposition").value("Свёкла, капуста"))
                .andExpect(jsonPath("$.cookingTime").value(COOKING_TIME))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/v1/dishes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.balance").value(DISH_BALANCE))
                .andExpect(jsonPath("$.shortName").value("Борщ"))
                .andExpect(jsonPath("$.dishComposition").value("Свёкла, капуста"))
                .andExpect(jsonPath("$.cookingTime").value(COOKING_TIME));
    }

    /**
     * Проверяет, что дробный остаток не округляется до целого числа.
     */
    @Test
    void shouldRejectFractionalBalance() throws Exception {
        mockMvc.perform(post(DISH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "balance": 1.5,
                                    "shortName": "Суп",
                                    "dishComposition": "Овощи",
                                    "cookingTime": 20
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("должны быть целыми числами")));
    }

    /**
     * Проверяет валидацию названия блюда и времени приготовления.
     */
    @Test
    void shouldRejectBlankNameAndZeroCookingTime() throws Exception {
        mockMvc.perform(post(DISH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "balance": 5,
                                    "shortName": "   ",
                                    "dishComposition": "Овощи",
                                    "cookingTime": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("Название блюда не должно быть пустым")))
                .andExpect(jsonPath(MESSAGE_PATH).value(containsString("Время приготовления должно быть больше нуля")));
    }
}
