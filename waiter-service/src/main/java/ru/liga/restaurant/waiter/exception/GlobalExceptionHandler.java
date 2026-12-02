package ru.liga.restaurant.waiter.exception;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.liga.restaurant.waiter.dto.response.ErrorResponseDto;
import ru.liga.restaurant.waiter.entity.OrderStatus;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Обработка исключений и формирование ответов с ошибками.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Возвращает ошибку 404, если позиция меню не найдена.
     */
    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleMenuNotFound(MenuNotFoundException ex) {
        ErrorResponseDto error = new ErrorResponseDto(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    /**
     * Возвращает ошибку 409 при удалении используемой позиции меню.
     */
    @ExceptionHandler(MenuInUseException.class)
    public ResponseEntity<ErrorResponseDto> handleMenuInUse(MenuInUseException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponseDto(HttpStatus.CONFLICT.value(), ex.getMessage()));
    }

    /**
     * Возвращает ошибку 404, если заказ не найден.
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleOrderNotFound(OrderNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    /**
     * Возвращает ошибку 503 при неудачном обращении к кухне.
     */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponseDto> handleKitchenError(FeignException ex) {
        log.error("Ошибка взаимодействия с kitchen-service", ex);
        ErrorResponseDto error = new ErrorResponseDto(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Не удалось обратиться к кухне. Попробуйте позже");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    /**
     * Возвращает ошибку 400 при некорректном теле запроса.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleUnreadableBody(HttpMessageNotReadableException ex) {
        String message = "Некорректное тело запроса: проверьте формат JSON и типы полей";
        if (ex.getCause() instanceof MismatchedInputException cause) {
            if (cause.getTargetType() == OrderStatus.class) {
                message = "Укажите статус заказа по имени. Допустимые статусы: "
                        + Arrays.toString(OrderStatus.values());
            } else if (cause.getTargetType() == Long.class || cause.getTargetType() == Integer.class) {
                message = "Идентификаторы и количество должны быть целыми числами без дробной части";
            }
        }
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

    /**
     * Возвращает ошибку 400 при неверном типе параметра.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Некорректное значение параметра '" + ex.getName() + "'";
        if (ex.getRequiredType() == OrderStatus.class) {
            message += ". Допустимые статусы: " + Arrays.toString(OrderStatus.values());
        } else {
            message += ": ожидается "
                    + (ex.getRequiredType() == Long.class || ex.getRequiredType() == int.class
                            ? "целое число" : "значение подходящего типа");
        }
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

    /**
     * Возвращает ошибку 400 с описанием нарушений валидации.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ErrorResponseDto error = new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    /**
     * Возвращает ошибку 400 с описанием некорректных данных.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponseDto error = new ErrorResponseDto(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }
}
