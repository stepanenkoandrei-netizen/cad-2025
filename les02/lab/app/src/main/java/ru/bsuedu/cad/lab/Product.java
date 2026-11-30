package ru.bsuedu.cad.lab;

public class Product {
    private Long id;
    private String name;
    private Double price;
    private Integer quantity;

    public Product(Long id, String name, Double price, Integer quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
}
