
package com.petsalud.backendpetsalud.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.security.JwtUtils;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExpedienteMedicoController.class)
@Import(SecurityConfig.class)
class ExpedientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExpedienteMedicoService expedienteMedicoService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void agregarRegistro_withAdmin() throws Exception {

        Long mascotaId = 1L;
        Long veterinarioId = 2L;

        ExpedienteMedico registro = new ExpedienteMedico();
        ExpedienteMedico nuevoRegistro = new ExpedienteMedico();

        when(expedienteMedicoService.agregarRegistro(
                eq(mascotaId),
                eq(veterinarioId),
                any(ExpedienteMedico.class)
        )).thenReturn(nuevoRegistro);

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", mascotaId.toString())
                        .param("veterinarioId", veterinarioId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isOk());

        verify(expedienteMedicoService, times(1))
                .agregarRegistro(
                        eq(mascotaId),
                        eq(veterinarioId),
                        any(ExpedienteMedico.class)
                );
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    void agregarRegistro_withVeterinario() throws Exception {

        ExpedienteMedico registro = new ExpedienteMedico();

        when(expedienteMedicoService.agregarRegistro(
                anyLong(),
                anyLong(),
                any(ExpedienteMedico.class)
        )).thenReturn(registro);

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void agregarRegistro_serviceThrowsBadRequest() throws Exception {

        when(expedienteMedicoService.agregarRegistro(
                anyLong(),
                anyLong(),
                any(ExpedienteMedico.class)
        )).thenThrow(new IllegalArgumentException("Mascota no encontrada"));

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void agregarRegistro_unauthenticated_forbidden() throws Exception {

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(expedienteMedicoService);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void agregarRegistro_withCliente_forbidden() throws Exception {

        mockMvc.perform(post("/api/expedientes")
                        .param("mascotaId", "1")
                        .param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(expedienteMedicoService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerRegistroPorId_whenExists() throws Exception {

        Long id = 1L;
        ExpedienteMedico registro = new ExpedienteMedico();

        when(expedienteMedicoService.obtenerRegistroPorId(id))
                .thenReturn(Optional.of(registro));

        mockMvc.perform(get("/api/expedientes/{id}", id))
                .andExpect(status().isOk());

        verify(expedienteMedicoService, times(1))
                .obtenerRegistroPorId(id);
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    void obtenerRegistroPorId_whenNotExists() throws Exception {

        Long id = 1L;

        when(expedienteMedicoService.obtenerRegistroPorId(id))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/expedientes/{id}", id))
                .andExpect(status().isNotFound());

        verify(expedienteMedicoService, times(1))
                .obtenerRegistroPorId(id);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void obtenerRegistroPorId_withCliente_forbidden() throws Exception {

        mockMvc.perform(get("/api/expedientes/{id}", 1L))
                .andExpect(status().isForbidden());

        verifyNoInteractions(expedienteMedicoService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarRegistrosPorMascota_whenExists() throws Exception {

        Long mascotaId = 1L;

        List<ExpedienteMedico> registros =
                List.of(new ExpedienteMedico(), new ExpedienteMedico());

        when(expedienteMedicoService.listarRegistrosPorMascota(mascotaId))
                .thenReturn(registros);

        mockMvc.perform(get("/api/expedientes/mascota/{mascotaId}", mascotaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));

        verify(expedienteMedicoService, times(1))
                .listarRegistrosPorMascota(mascotaId);
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    void listarRegistrosPorMascota_whenEmpty() throws Exception {

        Long mascotaId = 1L;

        when(expedienteMedicoService.listarRegistrosPorMascota(mascotaId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/expedientes/mascota/{mascotaId}", mascotaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void listarRegistrosPorMascota_withCliente_forbidden() throws Exception {

        mockMvc.perform(get("/api/expedientes/mascota/{mascotaId}", 1L))
                .andExpect(status().isForbidden());

        verifyNoInteractions(expedienteMedicoService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminarRegistro_withAdmin() throws Exception {

        Long id = 1L;

        doNothing().when(expedienteMedicoService).eliminarRegistro(id);

        mockMvc.perform(delete("/api/expedientes/{id}", id))
                .andExpect(status().isNoContent());

        verify(expedienteMedicoService, times(1))
                .eliminarRegistro(id);
    }

    @Test
    @WithMockUser(roles = "VETERINARIO")
    void eliminarRegistro_withVeterinario() throws Exception {

        Long id = 1L;

        mockMvc.perform(delete("/api/expedientes/{id}", id))
                .andExpect(status().isNoContent());

        verify(expedienteMedicoService, times(1))
                .eliminarRegistro(id);
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void eliminarRegistro_withCliente_forbidden() throws Exception {

        mockMvc.perform(delete("/api/expedientes/{id}", 1L))
                .andExpect(status().isForbidden());

        verifyNoInteractions(expedienteMedicoService);
    }
}
