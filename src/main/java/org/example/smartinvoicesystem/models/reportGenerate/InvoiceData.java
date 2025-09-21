package org.example.smartinvoicesystem.models.reportGenerate;

import org.example.smartinvoicesystem.models.Item;

import java.util.List;

public class InvoiceData {
    private int invoiceId;
    private String date;
    private String clientId;
    private String userId;
    private String total;
    private String paymentStatus;
    private List<Item> items;

    public InvoiceData(int invoiceId, String date, String clientId, String userId,
                       String total, String paymentStatus, List<Item> items) {
        this.invoiceId = invoiceId;
        this.date = date;
        this.clientId = clientId;
        this.userId = userId;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.items = items;
    }

    public int getInvoiceId() { return invoiceId; }
    public String getDate() { return date; }
    public String getClientId() { return clientId; }
    public String getUserId() { return userId; }
    public String getTotal() { return total; }
    public String getPaymentStatus() { return paymentStatus; }
    public List<Item> getItems() { return items; }
}
