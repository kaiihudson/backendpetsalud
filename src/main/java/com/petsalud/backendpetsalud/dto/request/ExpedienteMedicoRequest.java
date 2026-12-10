package com.petsalud.backendpetsalud.dto.request;

public record ExpedienteMedicoRequest(
        String descripcion,
        String diagnostico,
        String tratamiento
) {
}
