package com.example.clase_sabado.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ShoppingItem {
    public static final String STATUS_PENDING = "pendiente";
    public static final String STATUS_PURCHASED = "comprado";

    private int id;
    private String productName;
    private String status;
    private String date;

    public ShoppingItem() {
        this.status = STATUS_PENDING;
        this.date = getCurrentDate();
    }

    public ShoppingItem(String productName) {
        this.productName = productName;
        this.status = STATUS_PENDING;
        this.date = getCurrentDate();
    }

    public ShoppingItem(int id, String productName, String status, String date) {
        this.id = id;
        this.productName = productName;
        this.status = status;
        this.date = date;
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isPurchased() {
        return STATUS_PURCHASED.equals(status);
    }

    public void toggleStatus() {
        this.status = isPurchased() ? STATUS_PENDING : STATUS_PURCHASED;
    }
}
