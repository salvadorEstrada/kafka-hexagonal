package com.estrada.inventory.application.service;

import com.estrada.inventory.application.ports.input.InitializeInventoryUseCase;

import com.estrada.inventory.application.ports.output.InventoryRepositoryPort;
import com.estrada.inventory.domain.models.Inventory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InitializeInventoryService implements InitializeInventoryUseCase {
    private final InventoryRepositoryPort inventoryRepositoryPort;

    public InitializeInventoryService(InventoryRepositoryPort inventoryRepositoryPort) {
        this.inventoryRepositoryPort = inventoryRepositoryPort;
    }

    @Override
    public void execute(String sku, Integer initialStock ) {
        //Idempotencia: Verifica si ya existe para no duplicar por intentos de kafka
        if(!inventoryRepositoryPort.existsBySku(sku)){
            try{
                Inventory inventory = new Inventory(sku,initialStock);// Nace con cantidad 0
                inventoryRepositoryPort.save(inventory);
                log.info("Inventario inicioalizado con exito para el SKU: {}", sku);
            }catch(Exception e){
                // Manejo preventivo si otra instancia insertó el SKU al mismo milisegundo
                log.warn("No se pudo guardar el inventario para el SKU: {}. Posible registro duplicado concurrente. Detalle: {}", sku, e.getMessage() );
            }
        }else{
            log.info("El sku {} ya cuenta con un inventario inicializado. Mensaje omitido de forma idempotente. ", sku);
        }
    }


    /*@Override
    public void execute(String sku) {
        // Idempotencia: Verificar si ya existe para no duplicar por reintentos de Kafka
        if(!inventoryRepositoryPort.existsBySku(sku)){
            Inventory inventory = new Inventory(sku);// Nace con cantidad 0
            inventoryRepositoryPort.save(inventory);
        }*/

}

