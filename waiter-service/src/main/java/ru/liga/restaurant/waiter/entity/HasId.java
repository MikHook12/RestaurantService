package ru.liga.restaurant.waiter.entity;

/**
 * Объект с идентификатором для хранения в общем репозитории.
 */
public interface HasId {

    /**
     * Возвращает идентификатор объекта.
     */
    Long getId();

    /**
     * Устанавливает идентификатор объекта.
     */
    void setId(Long id);
}
