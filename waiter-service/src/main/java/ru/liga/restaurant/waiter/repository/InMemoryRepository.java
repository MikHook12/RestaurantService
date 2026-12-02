package ru.liga.restaurant.waiter.repository;

import ru.liga.restaurant.waiter.entity.HasId;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/**
 * Общее хранилище сущностей в памяти приложения.
 */
public abstract class InMemoryRepository<T extends HasId> {

    private final Map<Long, T> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    protected List<T> findAll(Predicate<T> filter) {
        return storage.values().stream()
                .filter(filter)
                .sorted(Comparator.comparing(HasId::getId))
                .toList();
    }

    /**
     * Возвращает страницу по возрастанию ID. Номер первой страницы — 0.
     */
    public List<T> findAll(int page, int size) {
        return findAll(entity -> true, page, size);
    }

    /**
     * Применяет фильтр до выбора страницы. Номер первой страницы — 0.
     */
    protected List<T> findAll(Predicate<T> filter, int page, int size) {
        long offset = (long) page * size;
        return storage.values().stream()
                .filter(filter)
                .sorted(Comparator.comparing(HasId::getId))
                .skip(offset)
                .limit(size)
                .toList();
    }

    public long count() {
        return storage.size();
    }

    protected long count(Predicate<T> filter) {
        return storage.values().stream()
                .filter(filter)
                .count();
    }

    public Optional<T> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Возвращает только найденные записи. Отсутствующие ID проверяются в сервисе.
     */
    public List<T> findAllById(List<Long> ids) {
        return ids.stream()
                .distinct()
                .map(storage::get)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<T> saveAll(List<T> entities) {
        return entities.stream()
                .map(this::save)
                .toList();
    }

    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    protected boolean exists(Predicate<T> filter) {
        return storage.values().stream().anyMatch(filter);
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
