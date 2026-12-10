package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.VeterinarioDto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Veterinario;
import com.petsalud.backendpetsalud.repository.VeterinarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VeterinarioServiceTest {

    @Mock
    private VeterinarioRepository veterinarioRepository;

    private VeterinarioServiceImpl veterinarioService;

    @BeforeEach
    void setUp() {
        veterinarioService = new VeterinarioServiceImpl(veterinarioRepository);
    }

    private Usuario buildUsuario(Long id, String email, Rol rol) {
        return Usuario.builder()
                .id(id)
                .email(email)
                .password("password")
                .nombre("Juan")
                .apellido("Perez")
                .telefono("123456")
                .direccion("Calle 123")
                .rol(rol)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
    }

    private Veterinario buildVeterinario(Long id, String email) {
        return Veterinario.builder()
                .id(id)
                .email(email)
                .password("password")
                .nombre("Juan")
                .apellido("Perez")
                .telefono("123456")
                .direccion("Calle 123")
                .rol(Rol.VETERINARIO)
                .inicioTurno(LocalTime.of(9, 0))
                .finTurno(LocalTime.of(18, 0))
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
    }

    @Test
    public void agregarVet_withValidUser_returnsDto() {
        Usuario user = buildUsuario(1L, "vet@test.com", Rol.VETERINARIO);
        Veterinario saved = buildVeterinario(1L, "vet@test.com");
        saved.setInicioTurno(LocalTime.of(8, 0));
        saved.setFinTurno(LocalTime.of(17, 0));

        when(veterinarioRepository.save(any(Veterinario.class))).thenReturn(saved);

        VeterinarioDto result = veterinarioService.agregarVet(user, LocalTime.of(8, 0), LocalTime.of(17, 0));

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Juan", result.nombre());
        assertEquals("Perez", result.apellido());
        assertEquals("VETERINARIO", result.rol());
        assertEquals("08:00", result.inicioTurno());
        assertEquals("17:00", result.finTurno());
        verify(veterinarioRepository, times(1)).save(any(Veterinario.class));
    }

    @Test
    public void getVeterinarioById_withExistingId_returnsDto() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findById(5L)).thenReturn(Optional.of(vet));

        VeterinarioDto result = veterinarioService.getVeterinarioById(5L);

        assertNotNull(result);
        assertEquals(5L, result.id());
        assertEquals("vet@test.com", vet.getEmail());
        assertEquals("09:00", result.inicioTurno());
        assertEquals("18:00", result.finTurno());
        verify(veterinarioRepository, times(1)).findById(5L);
    }

    @Test
    public void getVeterinarioById_withNonExistentId_throwsException() {
        when(veterinarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> veterinarioService.getVeterinarioById(99L));
        assertEquals("Veterinario no encontrado", ex.getMessage());
    }

    @Test
    public void validateVeterinario_withMatchingId_returnsTrue() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));

        assertTrue(veterinarioService.validateVeterinario("vet@test.com", 5L));
    }

    @Test
    public void validateVeterinario_withDifferentId_returnsFalse() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));

        assertFalse(veterinarioService.validateVeterinario("vet@test.com", 99L));
    }

    @Test
    public void validateVeterinario_withUnknownEmail_throwsEntityNotFound() {
        when(veterinarioRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> veterinarioService.validateVeterinario("unknown@test.com", 5L));
    }

    @Test
    public void setTurno_withValidData_updatesShift() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");
        Veterinario saved = buildVeterinario(5L, "vet@test.com");
        saved.setInicioTurno(LocalTime.of(10, 0));
        saved.setFinTurno(LocalTime.of(19, 0));

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));
        when(veterinarioRepository.findById(5L)).thenReturn(Optional.of(vet));
        when(veterinarioRepository.save(any(Veterinario.class))).thenReturn(saved);

        VeterinarioDto result = veterinarioService.setTurno(5L, LocalTime.of(10, 0), LocalTime.of(19, 0), "vet@test.com");

        assertNotNull(result);
        assertEquals("10:00", result.inicioTurno());
        assertEquals("19:00", result.finTurno());
        verify(veterinarioRepository, times(1)).save(vet);
    }

    @Test
    public void setTurno_withInvalidVeterinario_throwsException() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> veterinarioService.setTurno(99L, LocalTime.of(10, 0), LocalTime.of(19, 0), "vet@test.com"));
        assertEquals("Veterinario no valido", ex.getMessage());
        verify(veterinarioRepository, never()).save(any());
    }

    @Test
    public void setTurno_withEqualTimes_throwsException() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> veterinarioService.setTurno(5L, LocalTime.of(10, 0), LocalTime.of(10, 0), "vet@test.com"));
        assertEquals("Turno no valido", ex.getMessage());
        verify(veterinarioRepository, never()).save(any());
    }

    @Test
    public void setTurno_withInicioAfterFim_throwsException() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> veterinarioService.setTurno(5L, LocalTime.of(19, 0), LocalTime.of(10, 0), "vet@test.com"));
        assertEquals("Turno no valido", ex.getMessage());
        verify(veterinarioRepository, never()).save(any());
    }

    @Test
    public void setTurno_withNonExistentId_throwsEntityNotFound() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));
        when(veterinarioRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> veterinarioService.setTurno(5L, LocalTime.of(10, 0), LocalTime.of(19, 0), "vet@test.com"));
        verify(veterinarioRepository, never()).save(any());
    }

    @Test
    public void setTurno_withNonVeterinarioRole_throwsException() {
        Veterinario vet = buildVeterinario(5L, "vet@test.com");
        vet.setRol(Rol.CLIENTE);

        when(veterinarioRepository.findByEmail("vet@test.com")).thenReturn(Optional.of(vet));
        when(veterinarioRepository.findById(5L)).thenReturn(Optional.of(vet));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> veterinarioService.setTurno(5L, LocalTime.of(10, 0), LocalTime.of(19, 0), "vet@test.com"));
        assertEquals("Usuario no es veterinario", ex.getMessage());
        verify(veterinarioRepository, never()).save(any());
    }
}
