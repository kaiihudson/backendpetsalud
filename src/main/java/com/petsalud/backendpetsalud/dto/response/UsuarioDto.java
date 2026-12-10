package com.petsalud.backendpetsalud.dto.response;

import org.springframework.hateoas.server.core.Relation;

import java.util.List;

@Relation(collectionRelation = "usuarios", itemRelation = "usuario")
public record UsuarioDto(
        Long id,
        String email,
        String nombre,
        String apellido,
        String telefono,
        String direccion,
        List<MascotaDto> mascotas
) {
}
