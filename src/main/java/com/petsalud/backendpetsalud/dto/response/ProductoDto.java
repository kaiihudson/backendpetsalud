package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;

@Relation(collectionRelation = "productos", itemRelation = "producto")
public record ProductoDto(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        String categoria,
        Long proveedorId
) {
}
