package org.example.smartinvoicesystem.models;

import javafx.beans.property.*;

public class Invoice {

    private final IntegerProperty id;
    private final StringProperty date;

    public Invoice(int id, String date) {
        this.id = new SimpleIntegerProperty(id);
        this.date = new SimpleStringProperty(date);
    }

    // Getters
    public int getId() {
        return id.get();
    }

    public String getDate() {
        return date.get();
    }

    // Property getters for TableView binding
    public IntegerProperty idProperty() {
        return id;
    }

    public StringProperty dateProperty() {
        return date;
    }

    // Setters (optional)
    public void setId(int id) {
        this.id.set(id);
    }

    public void setDate(String date) {
        this.date.set(date);
    }
}

