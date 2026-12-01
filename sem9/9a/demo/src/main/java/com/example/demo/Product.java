package com.example.demo;

public class Product {

    private int id;
    private String name;
    private Double price;
    private int quantity;
    private Category category;

    public Product(int id, String name, Double price,
                   int quantity, Category category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Category getCategory() { return category; }
    public void setCategory(Category category) {
        this.category = category;
    }
}
