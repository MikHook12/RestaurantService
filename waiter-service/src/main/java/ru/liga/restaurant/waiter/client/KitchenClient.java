package ru.liga.restaurant.waiter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.liga.restaurant.waiter.dto.request.KitchenCheckRequestDto;
import ru.liga.restaurant.waiter.dto.response.KitchenCheckResponseDto;

/**
 * Отправка запросов в сервис кухни через Feign.
 */
@FeignClient(name = "kitchen-service", url = "${kitchen-service.url}")
public interface KitchenClient {

    /**
     * Отправляет кухне запрос на проверку заказа.
     */
    @PostMapping("/api/v1/dishes/check")
    KitchenCheckResponseDto checkOrder(@RequestBody KitchenCheckRequestDto request);
}
