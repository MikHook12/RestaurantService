package ru.liga.restaurant.kitchen.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Блюдо кухни с остатком порций и временем приготовления.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Dish {

    private Long id;
    private Long balance;
    private String shortName;
    private String dishComposition;
    private Integer cookingTime;
}
