package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "citas", itemRelation = "cita")
public record CitaDto(
        Long id,
        String fechaHora,
        String estado,
        String motivo,
        Long mascotaId,
        Long veterinarioId,
        String nombreMascota,
        String nombreVeterinario) {
}
