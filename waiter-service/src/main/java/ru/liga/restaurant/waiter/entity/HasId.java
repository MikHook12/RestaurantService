package ru.liga.restaurant.waiter.entity;

/**
 * Объект с идентификатором для хранения в общем репозитории.
 */
public interface HasId {

    Long getId();

    void setId(Long id);
}
