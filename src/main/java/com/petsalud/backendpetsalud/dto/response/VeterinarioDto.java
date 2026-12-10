package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "veterinarios", itemRelation = "veterinario")
public record VeterinarioDto(Long id, String nombre, String apellido, String rol, String inicioTurno, String finTurno) {
}
