package org.example.smartinvoicesystem.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Product {

    private final IntegerProperty id;
    private final StringProperty name;
    private final DoubleProperty price;
    private final DoubleProperty buyPrice;
    private final IntegerProperty quantity;
    private final DoubleProperty tax;
    private final DoubleProperty discount;
    private final StringProperty category;
    private final ObjectProperty<LocalDate> addingDate;
    private final ObjectProperty<LocalDate> expireDate;

    // Constructor
    public Product(int id, String name, double price, double buyPrice, int quantity,
                   double tax, double discount, String category,
                   LocalDate addingDate, LocalDate expireDate) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.price = new SimpleDoubleProperty(price);
        this.buyPrice = new SimpleDoubleProperty(buyPrice);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.tax = new SimpleDoubleProperty(tax);
        this.discount = new SimpleDoubleProperty(discount);
        this.category = new SimpleStringProperty(category);
        this.addingDate = new SimpleObjectProperty<>(addingDate);
        this.expireDate = new SimpleObjectProperty<>(expireDate);
    }

    // Getters
    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public double getPrice() { return price.get(); }
    public double getBuyPrice() { return buyPrice.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getTax() { return tax.get(); }
    public double getDiscount() { return discount.get(); }
    public String getCategory() { return category.get(); }
    public LocalDate getAddingDate() { return addingDate.get(); }
    public LocalDate getExpireDate() { return expireDate.get(); }

    // Property getters (for TableView binding)
    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public DoubleProperty priceProperty() { return price; }
    public DoubleProperty buyPriceProperty() { return buyPrice; }
    public IntegerProperty quantityProperty() { return quantity; }
    public DoubleProperty taxProperty() { return tax; }
    public DoubleProperty discountProperty() { return discount; }
    public StringProperty categoryProperty() { return category; }
    public ObjectProperty<LocalDate> addingDateProperty() { return addingDate; }
    public ObjectProperty<LocalDate> expireDateProperty() { return expireDate; }

    // Setters
    public void setId(int id) { this.id.set(id); }
    public void setName(String name) { this.name.set(name); }
    public void setPrice(double price) { this.price.set(price); }
    public void setBuyPrice(double buyPrice) { this.buyPrice.set(buyPrice); }
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
    public void setTax(double tax) { this.tax.set(tax); }
    public void setDiscount(double discount) { this.discount.set(discount); }
    public void setCategory(String category) { this.category.set(category); }
    public void setAddingDate(LocalDate addingDate) { this.addingDate.set(addingDate); }
    public void setExpireDate(LocalDate expireDate) { this.expireDate.set(expireDate); }
}
