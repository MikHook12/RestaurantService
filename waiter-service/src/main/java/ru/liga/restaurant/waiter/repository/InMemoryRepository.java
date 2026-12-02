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
 *
 * @param <T> тип данных страницы
 */
public abstract class InMemoryRepository<T extends HasId> {

    private final Map<Long, T> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    /**
     * Возвращает найденные записи по возрастанию ID.
     */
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

    /**
     * Возвращает количество записей.
     */
    public long count() {
        return storage.size();
    }

    /**
     * Возвращает количество записей.
     */
    protected long count(Predicate<T> filter) {
        return storage.values().stream()
                .filter(filter)
                .count();
    }

    /**
     * Ищет запись по идентификатору.
     */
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

    /**
     * Сохраняет переданный список записей.
     */
    public List<T> saveAll(List<T> entities) {
        return entities.stream()
                .map(this::save)
                .toList();
    }

    /**
     * Сохраняет запись и назначает ID, если его ещё нет.
     */
    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    /**
     * Проверяет, есть ли запись, подходящая под условие.
     */
    protected boolean exists(Predicate<T> filter) {
        return storage.values().stream().anyMatch(filter);
    }

    /**
     * Проверяет наличие записи по идентификатору.
     */
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    /**
     * Удаляет запись по идентификатору и сообщает, была ли она найдена.
     */
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
