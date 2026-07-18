package com.cafe.cafe_management_system.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(length = 50)
    private String category;

    // How many units the admin currently has in stock
    @Column(nullable = false)
    private Integer quantityAvailable;

    // Lets admin hide an item from the menu even if stock > 0
    @Column(nullable = false)
    private boolean available = true;

    public MenuItem() {
    }

    public MenuItem(Long id, String name, String description, BigDecimal price,
                     String category, Integer quantityAvailable, boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.quantityAvailable = quantityAvailable;
        this.available = available;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getQuantityAvailable() { return quantityAvailable; }
    public void setQuantityAvailable(Integer quantityAvailable) { this.quantityAvailable = quantityAvailable; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}