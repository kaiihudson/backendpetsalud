package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "notificaciones", itemRelation = "notificacion")
public record NotificacionDto(
        Long id,
        String mensaje,
        String tipo,
        LocalDateTime fecha,
        Boolean leida,
        Long usuarioId
) {
}
