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
import org.example.smartinvoicesystem.models.Invoice;


import java.io.IOException;
import java.sql.*;
import java.util.function.Consumer;

public class CustomerInvoiceListView {

    @FXML private Label headingLabel;
    @FXML private TableView<Invoice> invoiceTable;
    @FXML private TableColumn<Invoice, Integer> invoiceIdColumn;
    @FXML private TableColumn<Invoice, String> invoiceDateColumn;
    @FXML private TableColumn<Invoice, Void> showPdfColumn;
    @FXML private TableColumn<Invoice, Void> downloadPdfColumn;
    @FXML private TableColumn<Invoice, Void> emailColumn;
    @FXML private TableColumn<Invoice, Void> printColumn;

    private ObservableList<Invoice> invoiceList = FXCollections.observableArrayList();
    private int clientId;

    // Call this method to set customer info dynamically
    public void setCustomer(int clientId, String name) {
        this.clientId = clientId;
        headingLabel.setText("Hello, " + name);
        loadInvoicesFromDB();
    }

    @FXML
    public void initialize() {
        invoiceIdColumn.setCellValueFactory(cell -> cell.getValue().idProperty().asObject());
        invoiceDateColumn.setCellValueFactory(cell -> cell.getValue().dateProperty());

        addButtonToColumn(showPdfColumn, "Show", invoice -> {
            System.out.println("Show PDF for invoice ID: " + invoice.getId());
        });

        addButtonToColumn(downloadPdfColumn, "Download", invoice -> {
            System.out.println("Download PDF for invoice ID: " + invoice.getId());
        });

        addButtonToColumn(emailColumn, "Email", invoice -> {
            System.out.println("Email invoice ID: " + invoice.getId());
        });

        addButtonToColumn(printColumn, "Print", invoice -> {
            System.out.println("Print invoice ID: " + invoice.getId());
        });

        invoiceTable.setItems(invoiceList);
    }

    private void loadInvoicesFromDB() {
        invoiceList.clear();
        String query = "SELECT id, invoice_date FROM invoices WHERE client_id = ?";

        try (Connection conn = ConnectDB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                invoiceList.add(new Invoice(
                        rs.getInt("id"),
                        rs.getString("invoice_date")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Failed to load invoices from DB.");
        }
    }

//    private void addButtonToColumn(TableColumn<Invoice, Void> column, String buttonText, InvoiceAction action) {
//        column.setCellFactory(col -> new TableCell<>() {
//            private final Button btn = new Button(buttonText);
//            {
//                btn.setOnAction(event -> {
//                    Invoice invoice = getTableView().getItems().get(getIndex());
//                    action.execute(invoice);
//                });
//            }
//
//            @Override
//            protected void updateItem(Void item, boolean empty) {
//                super.updateItem(item, empty);
//                setGraphic(empty ? null : btn);
//            }
//        });
//    }
private <T> void addButtonToColumn(TableColumn<T, Void> column, String buttonText, Consumer<T> action) {
    column.setCellFactory(col -> new TableCell<>() {
        private final Button btn = new Button(buttonText);

        {
            btn.setOnAction(event -> {
                T data = getTableView().getItems().get(getIndex());
                action.accept(data);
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
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/smartinvoicesystem/customer-list.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    private interface InvoiceAction {
        void execute(Invoice invoice);
    }
}
