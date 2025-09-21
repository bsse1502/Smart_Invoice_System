package org.example.smartinvoicesystem.models.reportGenerate;

import java.io.File;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.example.smartinvoicesystem.models.reportGenerate.InvoiceData;
import org.example.smartinvoicesystem.models.Item;

import java.io.File;
import java.io.FileOutputStream;

public class PdfReportGenerator implements ReportGenerator {

    @Override
    public void generate(InvoiceData invoice, File file) throws Exception {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            document.add(new Paragraph("INVOICE"));
            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Invoice ID: " + invoice.getInvoiceId()));
            document.add(new Paragraph("Date: " + invoice.getDate()));
            document.add(new Paragraph("Client ID: " + invoice.getClientId()));
            document.add(new Paragraph("Employee ID: " + invoice.getUserId()));
            document.add(new Paragraph("Total: $" + invoice.getTotal()));
            document.add(new Paragraph("Payment Status: " + invoice.getPaymentStatus()));
            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Items:"));

            if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
                for (Item item : invoice.getItems()) {
                    document.add(new Paragraph(
                            "Product " + item.getProductId() +
                                    " | Qty: " + item.getQuantity() +
                                    " | Unit Price: $" + item.getUnitPrice()
                    ));
                }
            } else {
                document.add(new Paragraph("No items added."));
            }

            document.add(new Paragraph("-------------------------------"));
            document.add(new Paragraph("Thank you for your business!"));

        } catch (DocumentException e) {
            e.printStackTrace();
        } finally {
            if (document.isOpen()) document.close();
        }
    }
}
