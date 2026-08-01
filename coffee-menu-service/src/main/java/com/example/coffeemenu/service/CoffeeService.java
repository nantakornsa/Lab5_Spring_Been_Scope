package com.example.coffeemenu.service;

import com.example.coffeemenu.model.Coffee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer.
 * Owns the in-memory List<Coffee> and all business logic (id generation,
 * lookup, add, update, delete). The Controller never touches the list
 * directly — it only calls methods on this class.
 */
@Service
public class CoffeeService {

    private final List<Coffee> coffees = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public CoffeeService() {
        // seed data so GET /coffees works immediately after startup
        coffees.add(new Coffee(nextId(), "Espresso", 45.0));
        coffees.add(new Coffee(nextId(), "Latte", 55.0));
    }

    private Long nextId() {
        return idCounter.incrementAndGet();
    }

    public List<Coffee> getAll() {
        return coffees;
    }

    public Optional<Coffee> getById(Long id) {
        return coffees.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    /** Bonus endpoint: case-insensitive partial match on name. */
    public List<Coffee> searchByName(String name) {
        String needle = name.toLowerCase();
        return coffees.stream()
                .filter(c -> c.getName().toLowerCase().contains(needle))
                .toList();
    }

    public Coffee add(Coffee coffee) {
        coffee.setId(nextId());
        coffees.add(coffee);
        return coffee;
    }

    public Optional<Coffee> update(Long id, Coffee updatedFields) {
        Optional<Coffee> existing = getById(id);
        existing.ifPresent(c -> {
            c.setName(updatedFields.getName());
            c.setPrice(updatedFields.getPrice());
        });
        return existing;
    }

    public boolean delete(Long id) {
        return coffees.removeIf(c -> c.getId().equals(id));
    }
}
