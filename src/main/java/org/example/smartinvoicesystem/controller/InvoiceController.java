package org.example.smartinvoicesystem.controller;


import javafx.beans.property.*;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import database.ConnectDB;
import org.example.smartinvoicesystem.models.Item;
import org.example.smartinvoicesystem.models.draft.DraftManager;
import org.example.smartinvoicesystem.models.draft.DraftMemento;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

public class InvoiceController {

    @FXML private ComboBox<String> clientIdField;
    @FXML private ComboBox<String> userIdField;
    @FXML private TextField dateField;
    @FXML private ComboBox<String> paymentStatusBox;
    @FXML private TextField totalField;

    @FXML private ComboBox<String> productIdField;
    @FXML private TextField quantityField;
    @FXML private TextField unitPriceField;

    @FXML private TableView<Item> itemTable;
    @FXML private TableColumn<Item, Integer> productIdColumn;
    @FXML private TableColumn<Item, Integer> quantityColumn;
    @FXML private TableColumn<Item, Double> priceColumn;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private Label statusLabel;

    private final ObservableList<Item> items = FXCollections.observableArrayList();
    private final org.example.smartinvoicesystem.models.draft.DraftSale draftSale = new org.example.smartinvoicesystem.models.draft.DraftSale();
    private final DraftManager draftManager = new DraftManager();

    @FXML
    public void initialize() {
        productIdColumn.setCellValueFactory(data -> data.getValue().productIdProperty().asObject());
        quantityColumn.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        priceColumn.setCellValueFactory(data -> data.getValue().unitPriceProperty().asObject());

        itemTable.setItems(items);

        paymentStatusBox.setItems(FXCollections.observableArrayList("Paid", "Unpaid", "Partial"));
        paymentStatusBox.setValue("Unpaid");

        dateField.setText(LocalDate.now().toString());

        loadComboBoxData("clients", clientIdField);
        loadComboBoxData("employees", userIdField);
        loadComboBoxData("products", productIdField);
    }

    private void loadComboBoxData(String table, ComboBox<String> comboBox) {
        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT id FROM " + table);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<String> ids = FXCollections.observableArrayList();
            while (rs.next()) {
                ids.add(String.valueOf(rs.getInt("id")));
            }
            comboBox.setItems(ids);
        } catch (SQLException e) {
            statusLabel.setText("Error loading " + table);
            e.printStackTrace();
        }
    }

    @FXML
    private void onClientSelected() {
        String selectedClientId = clientIdField.getValue();
        if (!isValidString(selectedClientId)) return;

        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT name, phone FROM clients WHERE id = ?")) {
            stmt.setInt(1, Integer.parseInt(selectedClientId));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                phoneField.setText(rs.getString("phone"));
                nameField.setEditable(false);
                phoneField.setEditable(false);
            } else {
                nameField.clear();
                phoneField.clear();
                nameField.setEditable(true);
                phoneField.setEditable(true);
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading client data.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (!isValidString(name) || !isValidString(phone)) {
            statusLabel.setText("Enter both name and phone.");
            return;
        }

        try (Connection conn = ConnectDB.getInstance().getConnection()) {
            // Check if customer already exists
            String checkSql = "SELECT id FROM clients WHERE name = ? AND phone = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, name);
                checkStmt.setString(2, phone);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    statusLabel.setText("Customer already exists with ID: " + rs.getInt("id"));
                    clientIdField.setValue(String.valueOf(rs.getInt("id")));
                    onClientSelected(); // auto-fill fields
                    return;
                }
            }

            // Insert new customer
            String insertSql = "INSERT INTO clients (name, phone) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, name);
                insertStmt.setString(2, phone);
                int affected = insertStmt.executeUpdate();

                if (affected > 0) {
                    ResultSet keys = insertStmt.getGeneratedKeys();
                    if (keys.next()) {
                        String newId = String.valueOf(keys.getInt(1));
                        clientIdField.getItems().add(newId);
                        clientIdField.setValue(newId);
                        statusLabel.setText("Customer added!");
                        onClientSelected(); // auto-fill fields
                    }
                }
            }

        } catch (SQLException e) {
            statusLabel.setText("Error adding customer.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResetCustomer() {
        nameField.clear();
        phoneField.clear();
    }

    @FXML
    private void onProductSelected() {
        String productId = productIdField.getValue();
        if (!isValidString(productId)) return;

        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT price FROM products WHERE id = ?")) {

            stmt.setInt(1, Integer.parseInt(productId));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                unitPriceField.setText(String.format("%.2f", rs.getDouble("price")));
            }

        } catch (SQLException e) {
            statusLabel.setText("Error fetching product price.");
            e.printStackTrace();
        }
    }


    @FXML
    private void handleAddItem() {
        String productIdStr = productIdField.getValue();
        String quantityStr = quantityField.getText();
        String priceStr = unitPriceField.getText();

        if (!isValidString(productIdStr) || !isValidString(quantityStr) || !isValidString(priceStr)) {
            statusLabel.setText("Select product and enter quantity.");
            return;
        }

        int productId;
        int quantity;
        double price;

        try {
            productId = Integer.parseInt(productIdStr.trim());
            quantity = Integer.parseInt(quantityStr.trim());
            price = Double.parseDouble(priceStr.trim());

            if (quantity <= 0 || price < 0) {
                statusLabel.setText("Quantity must be > 0 and price >= 0.");
                return;
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid quantity or price.");
            return;
        }

        // Check available quantity from database
        String quantityQuery = "SELECT quantity FROM products WHERE id = ?";
        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(quantityQuery)) {

            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int availableQuantity = rs.getInt("quantity");
                    if (quantity > availableQuantity) {
                        statusLabel.setText("Insufficient quantity! Available: " + availableQuantity);
                        return;
                    }
                } else {
                    statusLabel.setText("Product not found.");
                    return;
                }
            }

            // Check if product already exists in items
            boolean found = false;
            for (Item item : items) {
                if (item.getProductId() == productId) {
                    // Update quantity and price
                    item.setQuantity(item.getQuantity() + quantity);
                    item.setUnitPrice(price); // optional: update price if needed
                    found = true;
                    break;
                }
            }

            if (!found) {
                // Add new item
                items.add(new Item(productId, quantity, price));
            }

            // Refresh TableView to reflect changes
            itemTable.refresh();

            // Auto-save draft after adding/updating item
            saveCurrentDraft();

            // Clear input fields
            productIdField.setValue(null);
            quantityField.clear();
            unitPriceField.clear();

            statusLabel.setText(found ? "Item updated in list and draft saved." : "Product added to list and draft saved.");

        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Database error while checking quantity.");
        }
    }

    // Helper method to save current draft
    private void saveCurrentDraft() {
        ObservableList<DraftMemento.DraftItem> draftItems = FXCollections.observableArrayList();
        for (Item i : items) {
            draftItems.add(new DraftMemento.DraftItem(i.getProductId(), i.getQuantity(), i.getUnitPrice()));
        }
        draftSale.setItems(draftItems);
        draftManager.save(draftSale.saveToMemento());
    }


    @FXML
    private void handleCalculateTotal() {
        double total = 0;
        for (Item item : items) {
            total += item.getQuantity() * item.getUnitPrice();
        }
        totalField.setText(String.format("%.2f", total));
        statusLabel.setText("Total calculated.");
    }

    @FXML
    private void onCreateInvoice(ActionEvent event) {
        // Step 1: Get field values
        String clientIdStr = clientIdField.getValue() != null ? clientIdField.getValue().toString() : "";
        String userIdStr = userIdField.getValue() != null ? userIdField.getValue().toString() : "";
        String totalStr = totalField.getText() != null ? totalField.getText() : "";

        if (clientIdStr.isEmpty() || userIdStr.isEmpty() || totalStr.isEmpty()) {
            statusLabel.setText("Please fill client, user, and total fields.");
            return;
        }

        // Step 2: Optional: confirm adding customer
        Alert addCustomerAlert = new Alert(Alert.AlertType.CONFIRMATION);
        addCustomerAlert.setTitle("Add Customer");
        addCustomerAlert.setHeaderText("Do you want to add this customer?");
        addCustomerAlert.setContentText("Click YES to add customer, NO to skip.");
        if (addCustomerAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            addCustomerToDatabase(clientIdStr);
        }

        try {
            int clientId = Integer.parseInt(clientIdStr.trim());
            int userId = Integer.parseInt(userIdStr.trim());
            double total = Double.parseDouble(totalStr.trim());

            String sqlInvoice = "INSERT INTO invoices (client_id, user_id, invoice_date, total, payment_status) VALUES (?, ?, ?, ?, ?)";
            String sqlItem = "INSERT INTO invoice_items (invoice_id, product_id, quantity, per_unit_price) VALUES (?, ?, ?, ?)";

            try (Connection conn = ConnectDB.getInstance().getConnection();
                 PreparedStatement invoiceStmt = conn.prepareStatement(sqlInvoice, Statement.RETURN_GENERATED_KEYS)) {

                // Step 3: Insert invoice
                invoiceStmt.setInt(1, clientId);
                invoiceStmt.setInt(2, userId);
                invoiceStmt.setString(3, dateField.getText()); // Date type হলে conversion করতে হবে
                invoiceStmt.setDouble(4, total);
                invoiceStmt.setString(5, paymentStatusBox.getValue());
                int rows = invoiceStmt.executeUpdate();
                if (rows == 0) throw new SQLException("Invoice creation failed.");

                // Step 4: Get generated invoice ID
                ResultSet keys = invoiceStmt.getGeneratedKeys();
                if (keys.next()) {
                    int invoiceId = keys.getInt(1);

                    // Step 5: Insert items
                    if (!items.isEmpty()) {
                        try (PreparedStatement itemStmt = conn.prepareStatement(sqlItem)) {
                            for (Item item : items) {
                                itemStmt.setInt(1, invoiceId);
                                itemStmt.setInt(2, item.getProductId());
                                itemStmt.setInt(3, item.getQuantity());
                                itemStmt.setDouble(4, item.getUnitPrice());
                                itemStmt.addBatch();
                            }
                            itemStmt.executeBatch();
                        }
                    }

                    // Step 6: Optional: download, print, email
                    Alert downloadAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    downloadAlert.setTitle("Invoice Actions");
                    downloadAlert.setHeaderText("Invoice created successfully!");
                    downloadAlert.setContentText("Choose an action for the invoice:");

                    ButtonType downloadBtn = new ButtonType("Download");
                    ButtonType printBtn = new ButtonType("Print");
                    ButtonType emailBtn = new ButtonType("Email");
                    ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                    downloadAlert.getButtonTypes().setAll(downloadBtn, printBtn, emailBtn, cancelBtn);

                    Optional<ButtonType> result = downloadAlert.showAndWait();
                    if (result.isPresent()) {
                        if (result.get() == downloadBtn) downloadInvoice(invoiceId);
                        else if (result.get() == printBtn) printInvoice(invoiceId);
                        else if (result.get() == emailBtn) emailInvoice(invoiceId);
                    }

                    // Step 7: Clear UI
                    statusLabel.setText("Invoice created!");
                    items.clear();
                    itemTable.refresh();
                    totalField.clear();
                }

            }

        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid client, user, or total value.");
        } catch (SQLException e) {
            statusLabel.setText("Error creating invoice.");
            e.printStackTrace();
        }
    }

    // Add customer helper
    private void addCustomerToDatabase(String clientIdStr) {
        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT OR IGNORE INTO clients (id) VALUES (?)")) {
            stmt.setInt(1, Integer.parseInt(clientIdStr.trim()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        }
    }

    private void downloadInvoice(int invoiceId) {
        // 1️⃣ FileChooser দিয়ে Save location নেওয়া
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Invoice PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        Stage stage = (Stage) totalField.getScene().getWindow(); // totalField হলো UI element
        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            System.out.println("User cancelled save dialog.");
            return;
        }

        // 2️⃣ Document তৈরি ও write করা
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // 3️⃣ Static invoice content + optional fields from UI
            String clientIdStr = clientIdField.getValue() != null ? clientIdField.getValue().toString() : "N/A";
            String userIdStr = userIdField.getValue() != null ? userIdField.getValue().toString() : "N/A";
            String totalStr = totalField.getText() != null ? totalField.getText() : "0";

            document.add(new Paragraph("INVOICE"));
            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Invoice ID: " + invoiceId));
            document.add(new Paragraph("Date: " + (dateField.getText().isEmpty() ? "2025-09-19" : dateField.getText())));
            document.add(new Paragraph("Client ID: " + clientIdStr));
            document.add(new Paragraph("Employee ID: " + userIdStr));
            document.add(new Paragraph("Total: $" + totalStr));
            document.add(new Paragraph("Payment Status: " + (paymentStatusBox.getValue() != null ? paymentStatusBox.getValue() : "N/A")));
            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Items:"));

            if (!items.isEmpty()) {
                for (Item item : items) {
                    document.add(new Paragraph(
                            "Product " + item.getProductId() + " | Qty: " + item.getQuantity() + " | Unit Price: $" + item.getUnitPrice()
                    ));
                }
            } else {
                // Static items if none added
                document.add(new Paragraph("Product 1 | Qty: 2 | Unit Price: $20"));
                document.add(new Paragraph("Product 2 | Qty: 3 | Unit Price: $20"));
            }

            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Thank you for your business!"));

            System.out.println("Invoice saved to: " + file.getAbsolutePath());

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        } finally {
            if (document.isOpen()) document.close();
        }
    }


    private void printInvoice(int invoiceId) {
        System.out.println("Printing invoice with ID: " + invoiceId);
    }

    private void emailInvoice(int invoiceId) {
        System.out.println("Emailing invoice with ID: " + invoiceId);
    }


    @FXML
    private void handleUndoDraft() {
        // Table থেকে selected items পাওয়া
        ObservableList<Item> selectedItems = itemTable.getSelectionModel().getSelectedItems();

        if (selectedItems == null || selectedItems.isEmpty()) {
            statusLabel.setText("No item selected to remove!");
            return;
        }
        itemTable.getItems().removeAll(selectedItems);
        items.removeAll(selectedItems);
        saveCurrentDraft();
        statusLabel.setText("Selected item(s) removed and draft updated!");
    }

    @FXML
    private void onBackClick(javafx.event.ActionEvent event) {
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



    // Utility method to check null or empty string
    private boolean isValidString(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
