package com.example.coffeemenu.model;

/**
 * Model layer.
 * Plain data holder for a coffee menu item. No business logic here —
 * that belongs in the Service layer.
 */
public class Coffee {

    private Long id;
    private String name;
    private double price;

    public Coffee() {
        // required by Jackson for JSON deserialization
    }

    public Coffee(Long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
