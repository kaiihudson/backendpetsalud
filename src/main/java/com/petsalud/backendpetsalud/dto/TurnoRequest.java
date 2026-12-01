package com.petsalud.backendpetsalud.dto;

import org.springframework.lang.NonNull;

public record TurnoRequest(
        @NonNull String inicioTurno,
        @NonNull String fimTurno) {
}
