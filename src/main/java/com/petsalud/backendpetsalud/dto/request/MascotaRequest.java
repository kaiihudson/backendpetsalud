package com.petsalud.backendpetsalud.dto.request;

import java.time.LocalDate;

public record MascotaRequest(
        String nombre,
        String especie,
        String raza,
        LocalDate fechaNacimiento,
        String sexo
) {
}
