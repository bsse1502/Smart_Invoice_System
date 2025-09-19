package org.example.smartinvoicesystem.models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class Item {
    private final IntegerProperty productId;
    private final IntegerProperty quantity;
    private final DoubleProperty unitPrice;

    public Item(int productId, int quantity, double unitPrice) {
        this.productId = new SimpleIntegerProperty(productId);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.unitPrice = new SimpleDoubleProperty(unitPrice);
    }

    // Getters
    public int getProductId() { return productId.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getUnitPrice() { return unitPrice.get(); }

    // Setters (to allow updating existing items)
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
    public void setUnitPrice(double unitPrice) { this.unitPrice.set(unitPrice); }

    // Properties for JavaFX binding
    public IntegerProperty productIdProperty() { return productId; }
    public IntegerProperty quantityProperty() { return quantity; }
    public DoubleProperty unitPriceProperty() { return unitPrice; }

    // Optional: increment quantity
    public void addQuantity(int qty) { this.quantity.set(this.quantity.get() + qty); }
}
