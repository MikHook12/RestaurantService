package ru.liga.restaurant.kitchen.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.kitchen.entity.Dish;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Хранение и поиск блюд в памяти.
 */
@Repository
public class DishRepository {

    private final Map<Long, Dish> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    public List<Dish> findByShortNameIn(Collection<String> shortNames) {
        Set<String> names = new HashSet<>(shortNames);
        return storage.values().stream()
                .filter(dish -> names.contains(dish.getShortName()))
                .sorted(Comparator.comparing(Dish::getId))
                .toList();
    }

    public Optional<Dish> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Dish save(Dish entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
