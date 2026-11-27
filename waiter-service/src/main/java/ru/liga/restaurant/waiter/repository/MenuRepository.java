package ru.liga.restaurant.waiter.repository;

import org.springframework.stereotype.Repository;
import ru.liga.restaurant.waiter.entity.Menu;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MenuRepository {

    private final Map<Long, Menu> storage = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong();

    public List<Menu> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Menu::getId))
                .toList();
    }

    public Optional<Menu> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }


    public Menu save(Menu menu) {
        if (menu.getId() == null) {
            menu.setId(idGenerator.incrementAndGet());
        }
        storage.put(menu.getId(), menu);
        return menu;
    }


    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }


    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}

    

