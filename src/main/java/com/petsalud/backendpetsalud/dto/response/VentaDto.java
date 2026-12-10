package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Relation(collectionRelation = "ventas", itemRelation = "venta")
public record VentaDto(
        Long id,
        LocalDateTime fecha,
        BigDecimal total,
        UsuarioDto usuario,
        List<ProductoDto> productos
) {
}
