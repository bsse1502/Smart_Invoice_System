package org.example.smartinvoicesystem.controller;

import database.ConnectDB;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.smartinvoicesystem.models.Product;
import org.example.smartinvoicesystem.models.alert.ProductAlert;
import org.example.smartinvoicesystem.models.alert.ProductAlertObserver;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class ProductController {

    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Double> buyPriceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, LocalDate> addingDateColumn;
    @FXML private TableColumn<Product, LocalDate> expireDateColumn;

    @FXML private TableView<Product> productTable;

    @FXML private TextField productNameField;
    @FXML private TextField priceField;
    @FXML private TextField buyPriceField;
    @FXML private TextField quantityField;
    @FXML private TextField taxField;
    @FXML private TextField discountField;
    @FXML private TextField categoryField;
    @FXML private DatePicker addingDatePicker;
    @FXML private DatePicker expireDatePicker;

    // Search fields
    @FXML private TextField searchNameField;
    @FXML private TextField searchCategoryField;

    @FXML private Button searchButton;
    @FXML private Button resetButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button addButton;

    // Called automatically when FXML loads
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        buyPriceColumn.setCellValueFactory(new PropertyValueFactory<>("buyPrice"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        addingDateColumn.setCellValueFactory(new PropertyValueFactory<>("addingDate"));
        expireDateColumn.setCellValueFactory(new PropertyValueFactory<>("expireDate"));

        loadProductsFromDatabase();

        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // Listen for row selection
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                productNameField.setText(newSelection.getName());
                priceField.setText(String.valueOf(newSelection.getPrice()));
                buyPriceField.setText(String.valueOf(newSelection.getBuyPrice()));
                quantityField.setText(String.valueOf(newSelection.getQuantity()));
                taxField.setText(String.valueOf(newSelection.getTax()));
                discountField.setText(String.valueOf(newSelection.getDiscount()));
                categoryField.setText(newSelection.getCategory());
                addingDatePicker.setValue(newSelection.getAddingDate());
                expireDatePicker.setValue(newSelection.getExpireDate());

                updateButton.setDisable(false);
                deleteButton.setDisable(false);
                addButton.setDisable(true);
            } else {
                onClearButton(null);
            }
        });
    }

    private void loadProductsFromDatabase() {
        ObservableList<Product> productList = FXCollections.observableArrayList();
        String query = "SELECT * FROM products";

        try (Connection conn = ConnectDB.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                double buyPrice = rs.getDouble("buy_price");
                int quantity = rs.getInt("quantity");
                double tax = rs.getDouble("tax");
                double discount = rs.getDouble("discount");
                String category = rs.getString("category");

                String addingDateStr = rs.getString("adding_date");
                LocalDate addingDate = (addingDateStr != null) ? LocalDate.parse(addingDateStr) : null;

                String expireDateStr = rs.getString("expire_date");
                LocalDate expireDate = (expireDateStr != null) ? LocalDate.parse(expireDateStr) : null;

                Product product = new Product(id, name, price, buyPrice, quantity, tax, discount, category, addingDate, expireDate);
                productList.add(product);

                ProductAlert productAlert = new ProductAlert(id, name, price, buyPrice, quantity, tax, discount, category, addingDate, expireDate);

                productAlert.addObserver((prod, message) -> {
                    // Console log
                    System.out.println("⚠️ ALERT for " + prod.getName() + ": " + message);

                    // JavaFX Alert (UI popup)
                    javafx.application.Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Product Alert");
                        alert.setHeaderText("Attention: " + prod.getName());
                        alert.setContentText(message);
                        alert.showAndWait();
                    });
                });
            }

            productTable.setItems(productList);

        } catch (SQLException e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
    }




    @FXML
    public void onAddButton() {
        try (Connection conn = ConnectDB.getInstance().getConnection()) {
            String insertSql = """
                INSERT INTO products (name, price, buy_price, quantity, tax, discount, category, adding_date, expire_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, productNameField.getText());
                pstmt.setDouble(2, Double.parseDouble(priceField.getText()));
                pstmt.setDouble(3, Double.parseDouble(buyPriceField.getText()));
                pstmt.setInt(4, Integer.parseInt(quantityField.getText()));
                pstmt.setDouble(5, Double.parseDouble(taxField.getText()));
                pstmt.setDouble(6, Double.parseDouble(discountField.getText()));
                pstmt.setString(7, categoryField.getText());
                pstmt.setString(8, addingDatePicker.getValue() != null ? addingDatePicker.getValue().toString() : null);
                pstmt.setString(9, expireDatePicker.getValue() != null ? expireDatePicker.getValue().toString() : null);

                pstmt.executeUpdate();
                System.out.println("New product added successfully.");
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Error adding product: " + e.getMessage());
        } finally {
            loadProductsFromDatabase();
            onClearButton(null);
        }
    }

    @FXML
    public void onSearchButton() {
        String name = searchNameField.getText().trim();
        String category = searchCategoryField.getText().trim();

        ObservableList<Product> filteredList = FXCollections.observableArrayList();
        String sql = "SELECT * FROM products WHERE name LIKE ? AND category LIKE ?";

        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + name + "%");
            pstmt.setString(2, "%" + category + "%");

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String pname = rs.getString("name");
                double price = rs.getDouble("price");
                double buyPrice = rs.getDouble("buy_price");
                int quantity = rs.getInt("quantity");
                double tax = rs.getDouble("tax");
                double discount = rs.getDouble("discount");
                String pcategory = rs.getString("category");

                String addingDateStr = rs.getString("adding_date");
                LocalDate addingDate = (addingDateStr != null) ? LocalDate.parse(addingDateStr) : null;

                String expireDateStr = rs.getString("expire_date");
                LocalDate expireDate = (expireDateStr != null) ? LocalDate.parse(expireDateStr) : null;

                filteredList.add(new Product(id, pname, price, buyPrice, quantity, tax, discount, pcategory, addingDate, expireDate));
            }

            productTable.setItems(filteredList);

        } catch (SQLException e) {
            System.out.println("Search error: " + e.getMessage());
        }
    }

    @FXML
    public void onResetButton() {
        searchNameField.clear();
        searchCategoryField.clear();
        loadProductsFromDatabase();
    }

    @FXML
    public void onUpdateButton() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) return;

        try (Connection conn = ConnectDB.getInstance().getConnection()) {
            String sql = """
                UPDATE products SET name = ?, price = ?, buy_price = ?, quantity = ?, tax = ?, discount = ?,
                                    category = ?, adding_date = ?, expire_date = ? WHERE id = ?
                """;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, productNameField.getText());
                pstmt.setDouble(2, Double.parseDouble(priceField.getText()));
                pstmt.setDouble(3, Double.parseDouble(buyPriceField.getText()));
                pstmt.setInt(4, Integer.parseInt(quantityField.getText()));
                pstmt.setDouble(5, Double.parseDouble(taxField.getText()));
                pstmt.setDouble(6, Double.parseDouble(discountField.getText()));
                pstmt.setString(7, categoryField.getText());
                pstmt.setString(8, addingDatePicker.getValue() != null ? addingDatePicker.getValue().toString() : null);
                pstmt.setString(9, expireDatePicker.getValue() != null ? expireDatePicker.getValue().toString() : null);
                pstmt.setInt(10, selectedProduct.getId());

                pstmt.executeUpdate();
                System.out.println("Product updated successfully.");
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Error updating product: " + e.getMessage());
        } finally {
            loadProductsFromDatabase();
            onClearButton(null);
        }
    }

    @FXML
    public void onDeleteButton() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) return;

        try (Connection conn = ConnectDB.getInstance().getConnection()) {
            String sql = "DELETE FROM products WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, selectedProduct.getId());
                pstmt.executeUpdate();
                System.out.println("Product deleted successfully.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting product: " + e.getMessage());
        } finally {
            loadProductsFromDatabase();
            onClearButton(null);
        }
    }

    @FXML
    private void onBackButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smartinvoicesystem/admin-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void onClearButton(ActionEvent event) {
        productNameField.clear();
        priceField.clear();
        buyPriceField.clear();
        quantityField.clear();
        taxField.clear();
        discountField.clear();
        categoryField.clear();
        addingDatePicker.setValue(null);
        expireDatePicker.setValue(null);

        // Reset table selection and buttons
        productTable.getSelectionModel().clearSelection();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        addButton.setDisable(false);
    }


}

