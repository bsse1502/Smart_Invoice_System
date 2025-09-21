package org.example.smartinvoicesystem.models.reportGenerate;

import org.example.smartinvoicesystem.models.reportGenerate.InvoiceData;
import java.io.File;

public class InvoiceReport {
    protected ReportGenerator reportGenerator;

    public InvoiceReport(ReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
    }

    public void export(InvoiceData invoice, File file) throws Exception {
        reportGenerator.generate(invoice, file);
    }
}
