package com.rabin.rabinapp.model;

public class MaterialItem {
    private String name;
    private String unit;
    private double unitPrice;
    private String category;
    private int quantity = 0;

    public MaterialItem() {
    }

    public MaterialItem(String name, String unit, double unitPrice, String category) {
        this.name = name;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}

