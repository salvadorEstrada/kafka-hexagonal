package com.estrada.product.domain.model;


public class Product {
    private Long id;
    private Sku sku;          // Usamos el Value Object
    private String name;
    private String description;
    private Price price;        // Usamos el Value Object
    private boolean status;

    public Product(Long id, Sku sku, String name, String description, Price price, boolean status) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.status = status;
    }

    // Lógica de negocio semántica
    public void changePrice(Price newPrice) {
        if (newPrice == null) throw new IllegalArgumentException("El nuevo precio no puede ser nulo");
        this.price = newPrice;
    }


    public void deactivate() {
        this.status = false;
    }

    // Getters
    public Long getId() { return id; }
    public Sku getSku() { return sku; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Price getPrice() { return price; }
    public boolean isStatus() { return status; }
}
