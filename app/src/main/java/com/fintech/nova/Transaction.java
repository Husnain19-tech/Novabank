package com.fintech.nova;

import com.google.firebase.Timestamp;
import java.io.Serializable;

// Serializable add kiya hai taake agar transaction detail screen par data bhejna ho toh asani ho
public class Transaction implements Serializable {
    private String title;
    private Double amount;
    private String type;   // "Debit" ya "Credit"
    private Timestamp timestamp;
    private int icon;

    // Firebase Empty Constructor
    public Transaction() {
    }

    public Transaction(String title, Double amount, String type, Timestamp timestamp, int icon) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.timestamp = timestamp;
        this.icon = icon;
    }

    // Getters & Setters
    public String getTitle() { return title; }
    public Double getAmount() { return amount; }
    public String getType() { return type; }
    public Timestamp getTimestamp() { return timestamp; }
    public int getIcon() { return icon; }

    // Helper: Dashboard par amount ka color aur prefix decide karne ke liye
    public String getFormattedAmount() {
        String prefix = "Debit".equalsIgnoreCase(type) ? "- " : "+ ";
        return prefix + "PKR " + String.format("%,.0f", amount);
    }

    // Helper: Check karne ke liye ke amount red dikhani hai ya green
    public boolean isDebit() {
        return "Debit".equalsIgnoreCase(type);
    }
}