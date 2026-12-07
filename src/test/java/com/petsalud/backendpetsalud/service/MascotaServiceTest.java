package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private MascotaServiceImpl mascotaService;

    @BeforeEach
    void setUp() {
        mascotaService = new MascotaServiceImpl(mascotaRepository, usuarioRepository);
    }

    private Usuario buildPropietario(Long id) {
        return Usuario.builder()
                .id(id)
                .email("propietario@test.com")
                .password("password")
                .nombre("Juan")
                .apellido("Perez")
                .direccion("Calle 123")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
    }

    private Mascota buildMascota(Long id, String nombre) {
        return Mascota.builder()
                .id(id)
                .nombre(nombre)
                .especie("Perro")
                .raza("Labrador")
                .fechaNacimiento(LocalDate.of(2020, 5, 10))
                .sexo("Macho")
                .build();
    }

    @Test
    public void registrarMascota_withValidPropietario() {
        Usuario propietario = buildPropietario(1L);
        Mascota mascota = buildMascota(null, "Firulais");
        Mascota saved = buildMascota(10L, "Firulais");
        saved.setPropietario(propietario);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenReturn(saved);

        Mascota result = mascotaService.registrarMascota(mascota, 1L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Firulais", result.getNombre());
        assertEquals(propietario, result.getPropietario());
        assertEquals(propietario, mascota.getPropietario());
        verify(usuarioRepository, times(1)).findById(1L);
        verify(mascotaRepository, times(1)).save(mascota);
    }

    @Test
    public void registrarMascota_withNonExistentPropietario() {
        Mascota mascota = buildMascota(null, "Firulais");

        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(mascota, 99L));
        assertEquals("Propietario no encontrado", ex.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    public void obtenerMascotaPorId_withExistingId() {
        Mascota mascota = buildMascota(5L, "Rex");

        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(mascota));

        Optional<Mascota> result = mascotaService.obtenerMascotaPorId(5L);

        assertTrue(result.isPresent());
        assertEquals("Rex", result.get().getNombre());
        verify(mascotaRepository, times(1)).findById(5L);
    }

    @Test
    public void obtenerMascotaPorId_withNonExistentId() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Mascota> result = mascotaService.obtenerMascotaPorId(99L);

        assertTrue(result.isEmpty());
        verify(mascotaRepository, times(1)).findById(99L);
    }

    @Test
    public void actualizarMascota_withExistingId() {
        Mascota existing = buildMascota(5L, "Rex");
        Mascota updated = Mascota.builder()
                .nombre("Max")
                .especie("Gato")
                .raza("Siamés")
                .fechaNacimiento(LocalDate.of(2021, 1, 15))
                .sexo("Hembra")
                .build();
        Mascota saved = buildMascota(5L, "Max");
        saved.setEspecie("Gato");
        saved.setRaza("Siamés");
        saved.setFechaNacimiento(LocalDate.of(2021, 1, 15));
        saved.setSexo("Hembra");

        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(mascotaRepository.save(any(Mascota.class))).thenReturn(saved);

        Mascota result = mascotaService.actualizarMascota(5L, updated);

        assertNotNull(result);
        assertEquals("Max", result.getNombre());
        assertEquals("Gato", result.getEspecie());
        assertEquals("Siamés", result.getRaza());
        assertEquals(LocalDate.of(2021, 1, 15), result.getFechaNacimiento());
        assertEquals("Hembra", result.getSexo());
        verify(mascotaRepository, times(1)).findById(5L);
        verify(mascotaRepository, times(1)).save(existing);
    }

    @Test
    public void actualizarMascota_withNonExistentId() {
        Mascota updated = buildMascota(null, "Max");

        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(99L, updated));
        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    public void eliminarMascota_withExistingId() {
        mascotaService.eliminarMascota(5L);

        verify(mascotaRepository, times(1)).deleteById(5L);
    }

    @Test
    public void listarMascotasPorPropietario_withResults() {
        Mascota m1 = buildMascota(1L, "Firulais");
        Mascota m2 = buildMascota(2L, "Michi");
        List<Mascota> mascotas = List.of(m1, m2);

        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(mascotas);

        List<Mascota> result = mascotaService.listarMascotasPorPropietario(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Firulais", result.get(0).getNombre());
        assertEquals("Michi", result.get(1).getNombre());
        verify(mascotaRepository, times(1)).findByPropietarioId(1L);
    }

    @Test
    public void listarMascotasPorPropietario_withNoResults() {
        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(new ArrayList<>());

        List<Mascota> result = mascotaService.listarMascotasPorPropietario(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mascotaRepository, times(1)).findByPropietarioId(1L);
    }
}
