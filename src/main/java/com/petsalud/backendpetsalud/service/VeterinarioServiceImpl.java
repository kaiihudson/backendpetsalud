package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.VeterinarioDto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Veterinario;
import com.petsalud.backendpetsalud.repository.VeterinarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Objects;

@Service
public class VeterinarioServiceImpl implements VeterinarioService{

    private final VeterinarioRepository veterinarioRepository;

    public VeterinarioServiceImpl(VeterinarioRepository veterinarioRepository) {
        this.veterinarioRepository = veterinarioRepository;
    }

    private VeterinarioDto translateDto(Veterinario veterinario) {
        return new VeterinarioDto(
                veterinario.getId(),
                veterinario.getNombre(),
                veterinario.getApellido(),
                veterinario.getRol().toString(),
                veterinario.getInicioTurno().toString(),
                veterinario.getFinTurno().toString()
        );
    }

    @Override
    @Transactional
    public VeterinarioDto agregarVet(Usuario user, LocalTime horaInicio, LocalTime horaFim) {
        new Veterinario();
        Veterinario veterinario = Veterinario.builder()
                .inicioTurno(horaInicio)
                .finTurno(horaFim)
                .id(user.getId())
                .email(user.getEmail())
                .password(user.getPassword())
                .nombre(user.getNombre())
                .apellido(user.getApellido())
                .telefono(user.getTelefono())
                .direccion(user.getDireccion())
                .rol(user.getRol())
                .mascotas(user.getMascotas())
                .ventas(user.getVentas())
                .recompensas(user.getRecompensas())
                .notificaciones(user.getNotificaciones())
                .build();
        return translateDto(veterinarioRepository.save(veterinario));
    }

    @Override
    @Transactional(readOnly = true)
    public VeterinarioDto getVeterinarioById(Long id) {
        return translateDto(veterinarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Veterinario no encontrado")));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateVeterinario(String username, Long id){
        Veterinario vet = veterinarioRepository.findByEmail(username).orElseThrow(() -> new EntityNotFoundException("Veterinario no encontrado"));
        return (Objects.equals(vet.getId(), id));
    }

    @Override
    @Transactional
    public VeterinarioDto setTurno(Long id, LocalTime inicio, LocalTime fim, String username) {
        if(!validateVeterinario(username, id)){
            throw new IllegalArgumentException("Veterinario no valido");
        }
        if (inicio.equals(fim) || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Turno no valido");
        }
        Veterinario vet = veterinarioRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Veterinario no encontrado"));
        if(vet.getRol() != Rol.VETERINARIO) {
            throw new IllegalArgumentException("Usuario no es veterinario");
        }
        vet.setInicioTurno(inicio);
        vet.setFinTurno(fim);
        return translateDto(veterinarioRepository.save(vet));
    }
}
