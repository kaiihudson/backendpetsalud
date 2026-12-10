package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "expedientesMedicos", itemRelation = "expedienteMedico")
public record ExpedienteMedicoDto(
        Long id,
        LocalDateTime fecha,
        String descripcion,
        String diagnostico,
        String tratamiento,
        Long mascotaId,
        Long veterinarioId
) {
}
