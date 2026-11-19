package com.promo.finance.infra.storage;

import com.promo.finance.core.model.Transaction;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CsvExporter {
    public void export(String path, List<Transaction> transactions) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("id,type,category,amount,timestamp,description");
            for (Transaction t : transactions) {
                pw.printf("%s,%s,%s,%.2f,%s,%s%n",
                        t.getId(), t.getType(), t.getCategory(), t.getAmount(),
                        t.getTimestamp(), t.getDescription().replace(",", ";"));
            }
        }
    }
}