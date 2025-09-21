package org.example.smartinvoicesystem.models.alert;

import javafx.scene.control.Alert;

public class ProductAlertObserver implements Observer {
    @Override
    public void update(ProductAlert product, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Product Alert");
        alert.setHeaderText("Attention Needed!");
        alert.setContentText("Product: " + product.getName() + "\n" + message);
        alert.showAndWait();
    }
}
