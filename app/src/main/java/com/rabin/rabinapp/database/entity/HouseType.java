package com.rabin.rabinapp.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.Index;

@Entity(tableName = "house_types",
        indices = {@Index(value = {"type"}, unique = true)})
public class HouseType {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String type; // "Tipe 21", "Tipe 27", etc.
    private double luasBangunan;
    private String satuanLuas;
    private String deskripsi;
    private int kamarTidur;
    private int kamarMandi;
    private double totalCost;
    private double totalMaterial;
    private double totalLabor;
    private String location; // Jakarta or Riau
    private String category; // "Rumah Tinggal", "Komersial", "Vertikal", "Custom"
    private long createdAt;

    public HouseType() {
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public HouseType(String type, double luasBangunan, String satuanLuas, String deskripsi, 
                     int kamarTidur, int kamarMandi, double totalCost, double totalMaterial, 
                     double totalLabor, String location) {
        this.type = type;
        this.luasBangunan = luasBangunan;
        this.satuanLuas = satuanLuas;
        this.deskripsi = deskripsi;
        this.kamarTidur = kamarTidur;
        this.kamarMandi = kamarMandi;
        this.totalCost = totalCost;
        this.totalMaterial = totalMaterial;
        this.totalLabor = totalLabor;
        this.location = location;
        this.category = detectCategory(type);
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public HouseType(String type, double luasBangunan, String satuanLuas, String deskripsi, 
                     int kamarTidur, int kamarMandi, double totalCost, double totalMaterial, 
                     double totalLabor, String location, String category) {
        this.type = type;
        this.luasBangunan = luasBangunan;
        this.satuanLuas = satuanLuas;
        this.deskripsi = deskripsi;
        this.kamarTidur = kamarTidur;
        this.kamarMandi = kamarMandi;
        this.totalCost = totalCost;
        this.totalMaterial = totalMaterial;
        this.totalLabor = totalLabor;
        this.location = location;
        this.category = category != null ? category : detectCategory(type);
        this.createdAt = System.currentTimeMillis();
    }

    private String detectCategory(String type) {
        if (type == null) return "Rumah Tinggal";
        String lowerType = type.toLowerCase();
        if (lowerType.contains("ruko") || lowerType.contains("gedung") || lowerType.contains("kantor")) {
            return "Komersial";
        } else if (lowerType.contains("apartemen") || lowerType.contains("kost")) {
            return "Vertikal";
        } else {
            return "Rumah Tinggal";
        }
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getLuasBangunan() {
        return luasBangunan;
    }

    public void setLuasBangunan(double luasBangunan) {
        this.luasBangunan = luasBangunan;
    }

    public String getSatuanLuas() {
        return satuanLuas;
    }

    public void setSatuanLuas(String satuanLuas) {
        this.satuanLuas = satuanLuas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public int getKamarTidur() {
        return kamarTidur;
    }

    public void setKamarTidur(int kamarTidur) {
        this.kamarTidur = kamarTidur;
    }

    public int getKamarMandi() {
        return kamarMandi;
    }

    public void setKamarMandi(int kamarMandi) {
        this.kamarMandi = kamarMandi;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public double getTotalMaterial() {
        return totalMaterial;
    }

    public void setTotalMaterial(double totalMaterial) {
        this.totalMaterial = totalMaterial;
    }

    public double getTotalLabor() {
        return totalLabor;
    }

    public void setTotalLabor(double totalLabor) {
        this.totalLabor = totalLabor;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getCategory() {
        return category != null ? category : "Rumah Tinggal";
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

