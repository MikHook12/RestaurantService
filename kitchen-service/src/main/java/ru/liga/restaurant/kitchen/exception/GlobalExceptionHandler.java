package ru.liga.restaurant.kitchen.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.oxm.UnmarshallingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.liga.restaurant.kitchen.dto.response.ErrorResponseDto;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.stream.Collectors;

/**
 * Обработка исключений и формирование ответов с ошибками.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Возвращает ошибку 404, если блюдо не найдено.
     */
    @ExceptionHandler(DishNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(DishNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    /**
     * Возвращает ошибку 404, если заказ кухни не найден.
     */
    @ExceptionHandler(KitchenOrderNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleKitchenOrderNotFound(KitchenOrderNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    /**
     * Возвращает ошибку 400 с описанием нарушений валидации.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

    /**
     * Возвращает ошибку 400 при некорректном теле запроса.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleUnreadableBody(HttpMessageNotReadableException ex) {
        String message = "Некорректное тело запроса: проверьте формат JSON и типы полей";
        if (ex.getCause() instanceof MismatchedInputException cause
            && (cause.getTargetType() == Long.class || cause.getTargetType() == Integer.class)) {
            message = "Идентификаторы, остатки, количество и время приготовления должны быть целыми числами";
        }
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

    /**
     * Возвращает ошибку 400 при неверном типе параметра.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Некорректный формат параметра '" + ex.getName() + "'";
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

    /**
     * Возвращает ошибку 400 с описанием некорректных данных.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    /**
     * Возвращает ошибку 400 при некорректном XML блюда.
     */
    @ExceptionHandler(UnmarshallingFailureException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidXml(UnmarshallingFailureException ex) {
        String message = "Некорректный XML блюда: документ должен соответствовать XSD-схеме";
        String detail = ex.getMostSpecificCause().getMessage();

        if (detail != null && !detail.isBlank()) {
            message += ". Причина: " + detail;
        }

        log.warn("Отклонён некорректный XML блюда: {}", message);
        return ResponseEntity.badRequest()
                .body(new ErrorResponseDto(HttpStatus.BAD_REQUEST.value(), message));
    }

}
