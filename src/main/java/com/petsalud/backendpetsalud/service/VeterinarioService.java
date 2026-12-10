package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.VeterinarioDto;
import com.petsalud.backendpetsalud.entity.Usuario;

import java.time.LocalTime;

public interface VeterinarioService {
    VeterinarioDto agregarVet(Usuario user, LocalTime horaInicio, LocalTime horaFim);
    VeterinarioDto getVeterinarioById(Long id);
    VeterinarioDto setTurno(Long id, LocalTime inicio, LocalTime fim, String username);
    boolean validateVeterinario(String username, Long id);
}
