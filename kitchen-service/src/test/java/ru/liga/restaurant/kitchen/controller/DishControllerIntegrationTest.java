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
import org.springframework.transaction.annotation.Transactional;
import ru.liga.restaurant.kitchen.entity.Dish;
import ru.liga.restaurant.kitchen.repository.DishRepository;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционный тест API блюд.
 */
@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml",
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@Testcontainers
@AutoConfigureMockMvc
@Transactional
class DishControllerIntegrationTest {

    private static final String DISH_BY_ID_PATH = "/api/v1/dishes/{id}";
    private static final String SOUP_NAME = "Борщ";
    private static final int UPDATED_COOKING_TIME = 25;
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

    @Autowired
    private DishRepository repository;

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
                .andExpect(jsonPath("$.shortName").value(SOUP_NAME))
                .andExpect(jsonPath("$.dishComposition").value("Свёкла, капуста"))
                .andExpect(jsonPath("$.cookingTime").value(COOKING_TIME))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get(DISH_BY_ID_PATH, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.balance").value(DISH_BALANCE))
                .andExpect(jsonPath("$.shortName").value(SOUP_NAME))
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
    /**
     * Проверяет обновление только разрешённых полей и удаление блюда из БД.
     */
    @Test
    void shouldUpdateAndDeleteStoredDish() throws Exception {
        Dish dish = new Dish(null, (long) DISH_BALANCE, SOUP_NAME, "Овощи", COOKING_TIME);
        repository.insert(dish);
        assertTrue(dish.getId() > 0);

        mockMvc.perform(put(DISH_BY_ID_PATH, dish.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dishComposition": "Свёкла и зелень", "cookingTime": 25}
                                """))
                .andExpect(status().isOk());

        Dish updated = repository.findById(dish.getId());
        assertEquals("Свёкла и зелень", updated.getDishComposition());
        assertEquals(UPDATED_COOKING_TIME, updated.getCookingTime());
        assertEquals(SOUP_NAME, updated.getShortName());
        assertEquals((long) DISH_BALANCE, updated.getBalance());

        mockMvc.perform(delete(DISH_BY_ID_PATH, dish.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(DISH_BY_ID_PATH, dish.getId()))
                .andExpect(status().isNotFound());
    }

    /**
     * Проверяет суммирование повторяющихся блюд и поиск по названиям без списания остатков.
     */
    @Test
    void shouldCheckRepeatedDishAgainstStoredBalance() throws Exception {
        String soupName = "Тестовый борщ";
        Dish soup = new Dish(null, (long) DISH_BALANCE, soupName, "Овощи", COOKING_TIME);
        Dish unrelated = new Dish(null, 0L, "Кофе", "Зёрна", COOKING_TIME);
        repository.insert(soup);
        repository.insert(unrelated);

        assertEquals(List.of(soup.getId()), repository.findByShortNameIn(List.of(soupName)).stream()
                .map(Dish::getId).toList());

        mockMvc.perform(post(DISH_PATH + "/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"positions": [{"dishName": "Тестовый борщ", "quantity": 3},
                                               {"dishName": "Тестовый борщ", "quantity": 3}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canPrepare").value(false));

        assertEquals((long) DISH_BALANCE, repository.findById(soup.getId()).getBalance());
    }
}
