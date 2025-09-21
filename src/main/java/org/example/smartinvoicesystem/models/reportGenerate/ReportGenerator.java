package org.example.smartinvoicesystem.models.reportGenerate;

import java.io.File;

public interface ReportGenerator {
    void generate(InvoiceData invoice, File file) throws Exception;
}