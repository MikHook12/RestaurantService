package ru.liga.restaurant.kitchen.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.kitchen.entity.Dish;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DishRepository {
    
    private final Map<Long, Dish> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    public List<Dish> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Dish::getId))
                .toList();
    }

    public Optional<Dish> findByShortName(String shortName) {
        return findAll().stream()
                .filter(dish -> shortName.equals(dish.getShortName()))
                .findFirst();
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

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
