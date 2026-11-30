package ru.bsuedu.cad.lab;

import java.util.List;

public class ConsoleTableRenderer implements Renderer {
    @Override
    public void render(List<Product> products) {
        System.out.println("+----+------------------------------------------+----------+----------+");
        System.out.println("| ID | азвание                                 | ена     | ол-во   |");
        System.out.println("+----+------------------------------------------+----------+----------+");
        for (Product p : products) {
            System.out.printf("| %-2d | %-40s | %-8.2f | %-8d |%n",
                p.getId(), p.getName(), p.getPrice(), p.getQuantity());
        }
        System.out.println("+----+------------------------------------------+----------+----------+");
    }
}
