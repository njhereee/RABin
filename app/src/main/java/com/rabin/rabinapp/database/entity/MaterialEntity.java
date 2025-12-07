package com.rabin.rabinapp.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.Index;

@Entity(tableName = "materials", 
        indices = {@Index(value = {"location", "name"}, unique = true)})
public class MaterialEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String unit;
    private double unitPrice;
    private String category;
    private String location; // Jakarta or Riau

    public MaterialEntity() {
    }

    @Ignore
    public MaterialEntity(String name, String unit, double unitPrice, String category, String location) {
        this.name = name;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.category = category;
        this.location = location;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}

