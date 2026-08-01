package com.example.coffeemenu.controller;

import com.example.coffeemenu.model.Coffee;
import com.example.coffeemenu.service.CoffeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller layer.
 * Only responsible for: receiving HTTP requests, delegating to
 * CoffeeService, and shaping the HTTP response. Holds no data itself.
 */
@RestController
@RequestMapping("/coffees")
public class CoffeeController {

    private final CoffeeService coffeeService;

    public CoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    // GET /coffees
    @GetMapping
    public List<Coffee> getAll() {
        return coffeeService.getAll();
    }

    // Bonus: GET /coffees/search?name=...
    // Declared before /{id} so Spring matches the literal "search" path first.
    @GetMapping("/search")
    public List<Coffee> search(@RequestParam String name) {
        return coffeeService.searchByName(name);
    }

    // GET /coffees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Coffee> getById(@PathVariable Long id) {
        return coffeeService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // POST /coffees
    @PostMapping
    public ResponseEntity<Coffee> create(@RequestBody Coffee coffee) {
        Coffee created = coffeeService.add(coffee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /coffees/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Coffee> update(@PathVariable Long id, @RequestBody Coffee coffee) {
        return coffeeService.update(id, coffee)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // DELETE /coffees/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = coffeeService.delete(id);
        return removed
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
