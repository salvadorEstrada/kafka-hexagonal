package com.estrada.inventory.infrastructure.adapters.output.persistence.mappings;

import com.estrada.inventory.domain.models.Inventory;
import com.estrada.inventory.infrastructure.adapters.output.persistence.InventoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ObjectFactory;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    //Mapeo estandar de Dominio a Entidad de Base de datos
    InventoryEntity toEntity(Inventory domain);
    //Mapeo Standar de Entidad a Dominio
    Inventory toDomain(InventoryEntity entity);

    //Solución,  Fabrica que MapStruct  usará internamente para Instanciar el dominio(ira al constructor de 3 parametros)
    @ObjectFactory
    default Inventory createInventory(InventoryEntity entity){
        if(entity== null){
            return null;
        }
        return new Inventory(
                entity.getId(),
                entity.getSku(),
                entity.getQuantity()
        );
    }
}
