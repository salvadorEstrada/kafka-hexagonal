package com.estrada.inventory.domain.models;

public class Inventory {
    private Long id;
    private String sku; // Código único del producto
    private Integer quantity; // Stock disponible

    // Constructor para crear un inventario nuevo (Inicia en 0)
    public Inventory(String sku, Integer initialStock) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU no puede estar vacío");
        }
        if(initialStock== null || initialStock< 0){
            throw new IllegalArgumentException("EL stock inicial no puede ser nulo ni negative");
        }
        this.sku = sku;
        this.quantity = initialStock; // Regla de negocio: inicia sin stock
    }

    // Constructor para cuando la base de datos reconstituye el objeto
    public Inventory(Long id, String sku, Integer quantity) {
        this.id = id;
        this.sku = sku;
        this.quantity = quantity;
    }

    // Regla de negocio para modificar el stock más adelante
    public void addStock(Integer amount) {
        if (amount <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        this.quantity += amount;
    }
    //Regla de negocio, no permite cantidades inválidas ni saldo negativo
    public void reserveStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        if (quantity < amount) {
            throw new IllegalStateException("Stock insuficiente para el SKU " + sku);
        }

        quantity -= amount;
    }


    // Getters llanos
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public Integer getQuantity() { return quantity; }
}
