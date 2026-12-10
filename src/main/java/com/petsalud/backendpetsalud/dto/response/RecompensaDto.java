package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "recompensas", itemRelation = "recompensa")
public record RecompensaDto(
        Long id,
        Integer puntos,
        String descripcion,
        LocalDateTime fecha,
        Long usuarioId
) {
}
