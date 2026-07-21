package com.rabin.rabinapp.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "house_type_materials",
        foreignKeys = @ForeignKey(
                entity = HouseType.class,
                parentColumns = "id",
                childColumns = "houseTypeId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("houseTypeId")})
public class HouseTypeMaterial {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long houseTypeId;
    private String name;
    private String unit;
    private double unitPrice;
    private double quantity;
    private double subtotal;
    private String category; // Kategori pekerjaan

    public HouseTypeMaterial() {
    }

    @Ignore
    public HouseTypeMaterial(long houseTypeId, String name, String unit, double unitPrice, 
                            double quantity, String category) {
        this.houseTypeId = houseTypeId;
        this.name = name;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = unitPrice * quantity;
        this.category = category;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getHouseTypeId() {
        return houseTypeId;
    }

    public void setHouseTypeId(long houseTypeId) {
        this.houseTypeId = houseTypeId;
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
        this.subtotal = this.unitPrice * this.quantity;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
        this.subtotal = this.unitPrice * this.quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

