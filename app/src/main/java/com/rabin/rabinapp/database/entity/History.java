package com.rabin.rabinapp.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "history")
public class History implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private long date;
    private double totalAmount;
    private String pdfPath;
    private String excelPath;
    private String itemsJson; // JSON string untuk menyimpan list SummaryItem

    public History() {
    }

    @Ignore
    public History(String title, long date, double totalAmount, String pdfPath, String excelPath) {
        this.title = title;
        this.date = date;
        this.totalAmount = totalAmount;
        this.pdfPath = pdfPath;
        this.excelPath = excelPath;
    }

    @Ignore
    public History(String title, long date, double totalAmount, String pdfPath, String excelPath, String itemsJson) {
        this.title = title;
        this.date = date;
        this.totalAmount = totalAmount;
        this.pdfPath = pdfPath;
        this.excelPath = excelPath;
        this.itemsJson = itemsJson;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public String getExcelPath() {
        return excelPath;
    }

    public void setExcelPath(String excelPath) {
        this.excelPath = excelPath;
    }

    public String getItemsJson() {
        return itemsJson;
    }

    public void setItemsJson(String itemsJson) {
        this.itemsJson = itemsJson;
    }
}

