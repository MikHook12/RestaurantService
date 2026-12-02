package ru.liga.restaurant.kitchen.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.kitchen.entity.Dish;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Хранение и поиск блюд в памяти.
 */
@Repository
public class DishRepository {

    private final Map<Long, Dish> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    /**
     * Возвращает блюда с переданными названиями.
     */
    public List<Dish> findByShortNameIn(Collection<String> shortNames) {
        Set<String> names = new HashSet<>(shortNames);
        return storage.values().stream()
                .filter(dish -> names.contains(dish.getShortName()))
                .sorted(Comparator.comparing(Dish::getId))
                .toList();
    }

    /**
     * Ищет запись по идентификатору.
     */
    public Optional<Dish> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Сохраняет запись и назначает ID, если его ещё нет.
     */
    public Dish save(Dish entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    /**
     * Удаляет запись по идентификатору и сообщает, была ли она найдена.
     */
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
