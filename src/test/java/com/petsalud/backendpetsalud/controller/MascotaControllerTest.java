package com.petsalud.backendpetsalud.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.security.JwtUtils;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.MascotaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MascotaController.class)
@Import(SecurityConfig.class)
public class MascotaControllerTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MascotaService mascotaService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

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

    // POST /api/mascotas/propietario/{propietarioId}
    @Test
    @WithMockUser(roles = "CLIENTE")
    public void registrarMascota_returnsOk() throws Exception {
        Mascota mascota = buildMascota(null, "Firulais");
        Mascota saved = buildMascota(10L, "Firulais");
        when(mascotaService.registrarMascota(any(Mascota.class), eq(1L))).thenReturn(saved);

        mockMvc.perform(post("/api/mascotas/propietario/{propietarioId}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Firulais"));

        verify(mascotaService, times(1)).registrarMascota(any(Mascota.class), eq(1L));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void registrarMascota_propietarioNotFound_returns400() throws Exception {
        Mascota mascota = buildMascota(null, "Firulais");
        when(mascotaService.registrarMascota(any(Mascota.class), eq(99L)))
                .thenThrow(new IllegalArgumentException("Propietario no encontrado"));

        mockMvc.perform(post("/api/mascotas/propietario/{propietarioId}", 99L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isBadRequest());

        verify(mascotaService, times(1)).registrarMascota(any(Mascota.class), eq(99L));
    }

    @Test
    public void registrarMascota_withoutAuth_returns403() throws Exception {
        Mascota mascota = buildMascota(null, "Firulais");

        mockMvc.perform(post("/api/mascotas/propietario/{propietarioId}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isForbidden());

        verify(mascotaService, never()).registrarMascota(any(), any());
    }

    // GET /api/mascotas/{id}
    @Test
    @WithMockUser(roles = "CLIENTE")
    public void obtenerMascotaPorId_returnsMascota() throws Exception {
        Mascota mascota = buildMascota(5L, "Rex");
        when(mascotaService.obtenerMascotaPorId(5L)).thenReturn(Optional.of(mascota));

        mockMvc.perform(get("/api/mascotas/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nombre").value("Rex"));

        verify(mascotaService, times(1)).obtenerMascotaPorId(5L);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void obtenerMascotaPorId_notFound_returns404() throws Exception {
        when(mascotaService.obtenerMascotaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/mascotas/{id}", 99L)
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(mascotaService, times(1)).obtenerMascotaPorId(99L);
    }

    @Test
    public void obtenerMascotaPorId_withoutAuth_returns403() throws Exception {
        mockMvc.perform(get("/api/mascotas/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(mascotaService, never()).obtenerMascotaPorId(any());
    }

    // PUT /api/mascotas/{id}
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void actualizarMascota_asVeterinario_returnsOk() throws Exception {
        Mascota mascota = buildMascota(null, "Max");
        Mascota updated = buildMascota(5L, "Max");
        when(mascotaService.actualizarMascota(eq(5L), any(Mascota.class))).thenReturn(updated);

        mockMvc.perform(put("/api/mascotas/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nombre").value("Max"));

        verify(mascotaService, times(1)).actualizarMascota(eq(5L), any(Mascota.class));
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void actualizarMascota_notFound_returns400() throws Exception {
        Mascota mascota = buildMascota(null, "Max");
        when(mascotaService.actualizarMascota(eq(99L), any(Mascota.class)))
                .thenThrow(new IllegalArgumentException("Mascota no encontrada"));

        mockMvc.perform(put("/api/mascotas/{id}", 99L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isBadRequest());

        verify(mascotaService, times(1)).actualizarMascota(eq(99L), any(Mascota.class));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void actualizarMascota_asCliente_returns403() throws Exception {
        Mascota mascota = buildMascota(null, "Max");

        mockMvc.perform(put("/api/mascotas/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mascota)))
                .andExpect(status().isForbidden());

        verify(mascotaService, never()).actualizarMascota(any(), any());
    }

    // DELETE /api/mascotas/{id}
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void eliminarMascota_asVeterinario_returns204() throws Exception {
        mockMvc.perform(delete("/api/mascotas/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(mascotaService, times(1)).eliminarMascota(5L);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void eliminarMascota_asCliente_returns403() throws Exception {
        mockMvc.perform(delete("/api/mascotas/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(mascotaService, never()).eliminarMascota(any());
    }

    // GET /api/mascotas/propietario/{propietarioId}
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void listarMascotasPorPropietario_asVeterinario_returnsList() throws Exception {
        Mascota m1 = buildMascota(1L, "Firulais");
        Mascota m2 = buildMascota(2L, "Michi");
        when(mascotaService.listarMascotasPorPropietario(1L)).thenReturn(List.of(m1, m2));

        mockMvc.perform(get("/api/mascotas/propietario/{propietarioId}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Firulais"))
                .andExpect(jsonPath("$[1].nombre").value("Michi"));

        verify(mascotaService, times(1)).listarMascotasPorPropietario(1L);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void listarMascotasPorPropietario_asCliente_returns403() throws Exception {
        mockMvc.perform(get("/api/mascotas/propietario/{propietarioId}", 1L)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(mascotaService, never()).listarMascotasPorPropietario(any());
    }
}
