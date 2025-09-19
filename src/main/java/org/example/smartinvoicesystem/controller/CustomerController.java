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
import javafx.stage.Stage;
import org.example.smartinvoicesystem.models.Customer;

import java.io.IOException;
import java.sql.*;

public class CustomerController {

    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Integer> idColumn;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> addressColumn;
    @FXML private TableColumn<Customer, Void> showInvoiceColumn;

    @FXML private TextField searchField;
    @FXML private Label resultLabel;

    private ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set cell factories
        idColumn.setCellValueFactory(cell -> cell.getValue().idProperty().asObject());
        nameColumn.setCellValueFactory(cell -> cell.getValue().nameProperty());
        phoneColumn.setCellValueFactory(cell -> cell.getValue().phoneProperty());
        emailColumn.setCellValueFactory(cell -> cell.getValue().emailProperty());
        addressColumn.setCellValueFactory(cell -> cell.getValue().addressProperty());

        // Add Show Invoice button
        addShowInvoiceButton();

        // Load all customers
        loadCustomers();
        customerTable.setItems(customerList);
    }

    private void loadCustomers() {
        customerList.clear();
        try (Connection conn = ConnectDB.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, phone, email, address FROM clients")) {

            while (rs.next()) {
                customerList.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                ));
            }
        } catch (SQLException e) {
            resultLabel.setText("Failed to load customers.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            resultLabel.setText("Enter a name to search.");
            return;
        }

        ObservableList<Customer> searchResults = FXCollections.observableArrayList();

        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT id, name, phone, email, address FROM clients WHERE name LIKE ?")) {

            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                searchResults.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                ));
            }

            if (searchResults.isEmpty()) {
                resultLabel.setText("No customer found.");
            } else {
                resultLabel.setText(searchResults.size() + " customer(s) found.");
            }

            customerTable.setItems(searchResults);

        } catch (SQLException e) {
            resultLabel.setText("Search error.");
            e.printStackTrace();
        }
    }

    // Add button column for "Show Invoice"
    private void addShowInvoiceButton() {
        showInvoiceColumn.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Show");

            {
                btn.setOnAction(event -> {
                    Customer customer = getTableView().getItems().get(getIndex());
                    try {
                        // Load the CustomerInvoiceListView FXML
                        FXMLLoader loader = new FXMLLoader(
                                getClass().getResource("/org/example/smartinvoicesystem/customerInvoiceList-view.fxml")
                        );

                        Parent root = loader.load();

                        // Pass the selected customer and clientId to the controller
                        CustomerInvoiceListView controller = loader.getController();
                        controller.setCustomer(customer.getId(), customer.getName()); // ✅ correct
// now passing both arguments

                        // Show the new scene
                        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        Scene scene = new Scene(root);
                        stage.setScene(scene);
                        stage.setTitle("Invoices of " + customer.getName());
                        stage.centerOnScreen();
                        stage.show();

                    } catch (IOException e) {
                        e.printStackTrace();
                        System.err.println("Error loading CustomerInvoiceListView.fxml: " + e.getMessage());
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });
    }




    @FXML
    private void handleReset() {
        searchField.clear();
        resultLabel.setText("");
        customerTable.setItems(customerList); // Restore initial table
    }

    @FXML
    private void handleAddCustomer(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smartinvoicesystem/addCustomerForm.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 800, 600);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Add Customer");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading addCustomerForm.fxml: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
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
}
