package com.example.demo1;

import java.time.LocalDate;

public class Expense {

    private int id;
    private Double price;
    private LocalDate date;
    private Shop shop;
    private Category category;

    public Expense(int id, Double price, LocalDate date, Shop shop, Category category) {
        this.id = id;
        this.price = price;
        this.date = date;
        this.shop = shop;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
