package com.petsalud.backendpetsalud.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petsalud.backendpetsalud.dto.request.TurnoRequest;
import com.petsalud.backendpetsalud.dto.response.VeterinarioDto;
import com.petsalud.backendpetsalud.security.JwtUtils;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.VeterinarioService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VeterinarioController.class)
@Import(SecurityConfig.class)
public class VeterinarioControllerTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VeterinarioService veterinarioService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    private VeterinarioDto buildDto(Long id) {
        return new VeterinarioDto(id, "Juan", "Perez", "VETERINARIO", "09:00", "18:00");
    }

    // GET /api/veterinario/{id}
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void getVeterinario_asVeterinario_returnsOk() throws Exception {
        VeterinarioDto dto = buildDto(5L);
        when(veterinarioService.getVeterinarioById(5L)).thenReturn(dto);

        mockMvc.perform(get("/api/veterinario/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.inicioTurno").value("09:00"))
                .andExpect(jsonPath("$.finTurno").value("18:00"));

        verify(veterinarioService, times(1)).getVeterinarioById(5L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void getVeterinario_asAdmin_returnsOk() throws Exception {
        VeterinarioDto dto = buildDto(5L);
        when(veterinarioService.getVeterinarioById(5L)).thenReturn(dto);

        mockMvc.perform(get("/api/veterinario/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));

        verify(veterinarioService, times(1)).getVeterinarioById(5L);
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void getVeterinario_notFound_returns400() throws Exception {
        when(veterinarioService.getVeterinarioById(99L))
                .thenThrow(new EntityNotFoundException("Veterinario no encontrado"));

        mockMvc.perform(get("/api/veterinario/{id}", 99L)
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        verify(veterinarioService, times(1)).getVeterinarioById(99L);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void getVeterinario_asCliente_returns403() throws Exception {
        mockMvc.perform(get("/api/veterinario/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(veterinarioService, never()).getVeterinarioById(any());
    }

    // PUT /api/veterinario/turnos/{id}
    @Test
    @WithMockUser(roles = "VETERINARIO", username = "vet@test.com")
    public void setTurno_asVeterinario_returnsOk() throws Exception {
        TurnoRequest turno = new TurnoRequest("10:00", "19:00");
        VeterinarioDto dto = new VeterinarioDto(5L, "Juan", "Perez", "VETERINARIO", "10:00", "19:00");
        when(veterinarioService.setTurno(eq(5L), any(), any(), eq("vet@test.com"))).thenReturn(dto);

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicioTurno").value("10:00"))
                .andExpect(jsonPath("$.finTurno").value("19:00"));

        verify(veterinarioService, times(1)).setTurno(eq(5L), any(), any(), eq("vet@test.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN", username = "admin@test.com")
    public void setTurno_asAdmin_returnsOk() throws Exception {
        TurnoRequest turno = new TurnoRequest("08:00", "16:00");
        VeterinarioDto dto = new VeterinarioDto(5L, "Juan", "Perez", "VETERINARIO", "08:00", "16:00");
        when(veterinarioService.setTurno(eq(5L), any(), any(), eq("admin@test.com"))).thenReturn(dto);

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isOk());

        verify(veterinarioService, times(1)).setTurno(eq(5L), any(), any(), eq("admin@test.com"));
    }

    @Test
    @WithMockUser(roles = "VETERINARIO", username = "vet@test.com")
    public void setTurno_withInvalidTimeFormat_returns400() throws Exception {
        TurnoRequest turno = new TurnoRequest("invalid", "19:00");

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isBadRequest());

        verify(veterinarioService, never()).setTurno(any(), any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "VETERINARIO", username = "vet@test.com")
    public void setTurno_serviceThrows_returns400() throws Exception {
        TurnoRequest turno = new TurnoRequest("19:00", "10:00");
        when(veterinarioService.setTurno(eq(5L), any(), any(), eq("vet@test.com")))
                .thenThrow(new IllegalArgumentException("Turno no valido"));

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isBadRequest());

        verify(veterinarioService, times(1)).setTurno(eq(5L), any(), any(), eq("vet@test.com"));
    }

    @Test
    @WithMockUser(roles = "VETERINARIO", username = "vet@test.com")
    public void setTurno_veterinarioNotFound_returns400() throws Exception {
        TurnoRequest turno = new TurnoRequest("10:00", "19:00");
        when(veterinarioService.setTurno(eq(99L), any(), any(), eq("vet@test.com")))
                .thenThrow(new EntityNotFoundException("Veterinario no encontrado"));

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 99L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isBadRequest());

        verify(veterinarioService, times(1)).setTurno(eq(99L), any(), any(), eq("vet@test.com"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    public void setTurno_asCliente_returns403() throws Exception {
        TurnoRequest turno = new TurnoRequest("10:00", "19:00");

        mockMvc.perform(put("/api/veterinario/turnos/{id}", 5L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turno)))
                .andExpect(status().isForbidden());

        verify(veterinarioService, never()).setTurno(any(), any(), any(), any());
    }
}
