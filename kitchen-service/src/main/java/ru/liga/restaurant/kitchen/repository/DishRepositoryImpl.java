package ru.liga.restaurant.kitchen.repository;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import ru.liga.restaurant.kitchen.entity.Dish;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Хранение блюд в памяти до перезапуска приложения.
 */
@Repository
@ConditionalOnProperty(prefix = "kitchen.repository", name = "type", havingValue = "memory")
public class DishRepositoryImpl implements DishRepository {

    private final Map<Long, Dish> dishes = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    @Override
    public Dish findById(Long id) {
        Dish dish = dishes.get(id);
        return dish == null ? null : copy(dish);
    }

    @Override
    public int insert(Dish dish) {
        long id = idGenerator.incrementAndGet();
        dish.setId(id);
        dishes.put(id, copy(dish));
        return 1;
    }

    @Override
    public int update(Dish dish) {
        Dish updated = dishes.computeIfPresent(dish.getId(), (id, current) -> new Dish(
                id, current.getBalance(), current.getShortName(),
                dish.getDishComposition(), dish.getCookingTime()));
        return updated == null ? 0 : 1;
    }

    @Override
    public int deleteById(Long id) {
        return dishes.remove(id) == null ? 0 : 1;
    }

    @Override
    public List<Dish> findByShortNameIn(Collection<String> shortNames) {
        if (shortNames == null || shortNames.isEmpty()) {
            return List.of();
        }
        Set<String> names = new HashSet<>(shortNames);
        return dishes.values().stream()
                .filter(dish -> names.contains(dish.getShortName()))
                .sorted(Comparator.comparing(Dish::getId))
                .map(this::copy)
                .toList();
    }

    private Dish copy(Dish dish) {
        return new Dish(dish.getId(), dish.getBalance(), dish.getShortName(),
                dish.getDishComposition(), dish.getCookingTime());
    }
}
