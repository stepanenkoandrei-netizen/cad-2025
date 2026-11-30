package ru.bsuedu.cad.lab;

import java.util.ArrayList;
import java.util.List;

public class CSVParser implements Parser {
    @Override
    public List<Product> parse(String data) {
        List<Product> products = new ArrayList<>();
        String[] lines = data.split("\n");
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",");
            if (parts.length == 4) {
                products.add(new Product(
                    Long.parseLong(parts[0].trim()),
                    parts[1].trim(),
                    Double.parseDouble(parts[2].trim()),
                    Integer.parseInt(parts[3].trim())
                ));
            }
        }
        return products;
    }
}
