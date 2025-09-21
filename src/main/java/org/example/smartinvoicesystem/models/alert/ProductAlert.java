package org.example.smartinvoicesystem.models.alert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductAlert {
    private int id;
    private String name;
    private double price;
    private double buyPrice;
    private int quantity;
    private double tax;
    private double discount;
    private String category;
    private LocalDate addingDate;
    private LocalDate expireDate;

    private final List<Observer> observers = new ArrayList<>();

    public ProductAlert(int id, String name, double price, double buyPrice, int quantity,
                        double tax, double discount, String category,
                        LocalDate addingDate, LocalDate expireDate) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.buyPrice = buyPrice;
        this.quantity = quantity;
        this.tax = tax;
        this.discount = discount;
        this.category = category;
        this.addingDate = addingDate;
        this.expireDate = expireDate;

        checkAlerts();
    }

    // Observer add/remove
    public void addObserver(Observer observer) {
        observers.add(observer);
        checkAlerts();
    }

    private void notifyObservers(String message) {
        for (Observer obs : observers) {
            obs.update(this, message);
        }
    }

    // Alert conditions
    private void checkAlerts() {
        if (expireDate != null && expireDate.isBefore(LocalDate.now().plusDays(3))) {
            notifyObservers("This product will expire on: " + expireDate);
        }
        if (quantity < 5) {
            notifyObservers("Low stock! Only " + quantity + " left.");
        }
    }

    // Quantity update
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        checkAlerts();
    }

    // Expiry update
    public void setExpireDate(LocalDate expireDate) {
        this.expireDate = expireDate;
        checkAlerts();
    }

    // Getters
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpireDate() { return expireDate; }
}

