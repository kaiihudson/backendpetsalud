package com.petsalud.backendpetsalud.dto.request;

import java.math.BigDecimal;

public record ProductoRequest(
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        String categoria
) {
}
