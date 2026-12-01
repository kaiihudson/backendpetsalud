package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.security.JwtUtils;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CitaController.class)
@Import(SecurityConfig.class)
public class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private CitaService citaService;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void createAppointment_valid_success() throws Exception {
        Long mascotaId = 1L;
        Long veterinarioId =1L;
        String fechaHora = LocalDateTime.now().toString();
        String motivo = "someMotivo";

        Mascota mascota = new Mascota();
        new Usuario();
        Usuario usuario = Usuario.builder().rol(Rol.VETERINARIO).build();
        new Cita();
        Cita cita =  Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.now())
                .estado(AppointmentStatus.AGENDADA)
                .motivo(motivo)
                .mascota(mascota)
                .veterinario(usuario)
                .build();
        when(citaService.agendarCita(any(), any(), any(), any(), any())).thenReturn(cita);

        mockMvc.perform(
                post("/api/citas")
                        .with(csrf())
                        .param("mascotaId", mascotaId.toString())
                        .param( "veterinarioId", veterinarioId.toString())
                        .param("fechaHora", fechaHora)
                        .param("motivo", motivo))
                .andExpect(status().isOk());
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    public void createAppointment_invalidTime_hasOverlap_failure() throws Exception {
        Long mascotaId = 1L;
        Long veterinarioId =1L;
        String fechaHora = LocalDateTime.now().toString();
        String motivo = "someMotivo";

        when(citaService.agendarCita(any(), any(), any(), any(), any())).thenThrow(new IllegalArgumentException());

        mockMvc.perform(
                        post("/api/citas")
                                .with(csrf())
                                .param("mascotaId", mascotaId.toString())
                                .param( "veterinarioId", veterinarioId.toString())
                                .param("fechaHora", fechaHora)
                                .param("motivo", motivo))
                .andExpect(status().is4xxClientError());
    }
    @Test
    @WithMockUser
    public void getAppointment_valid() throws Exception {
        String motivo = "someMotivo";
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombreMascota")
                .build();

        new Usuario();
        Usuario usuario = Usuario.builder()
                .nombre("someNombreVeterinario")
                .rol(Rol.VETERINARIO)
                .build();
        new Cita();
        Cita cita =  Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.now())
                .estado(AppointmentStatus.AGENDADA)
                .motivo(motivo)
                .mascota(mascota)
                .veterinario(usuario)
                .build();
        Long citaId = 1L;
        when(citaService.obtenerCitaPorId(any())).thenReturn(Optional.of(cita));
        mockMvc.perform(
                        get("/api/citas/{id}", citaId)
                                .with(csrf())
                                .param("appointmentId", citaId.toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("AGENDADA"))
                .andExpect(jsonPath("$.nombreMascota").value("someNombreMascota"));
    }
    @Test
    @WithMockUser
    public void getAppointment_invalid() throws Exception {
        Long citaId = 1L;
        when(citaService.obtenerCitaPorId(any())).thenReturn(Optional.empty());
        mockMvc.perform(
                        get("/api/citas/{id}", citaId)
                                .with(csrf())
                )
                .andExpect(status().is4xxClientError());
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    public void putAppointment_valid() throws Exception {
        String motivo = "someMotivo";
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombreMascota")
                .build();
        new Usuario();
        Usuario usuario = Usuario.builder()
                .nombre("someNombreVeterinario")
                .rol(Rol.VETERINARIO)
                .build();
        new Cita();
        Cita cita =  Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.now())
                .estado(AppointmentStatus.COMPLETA)
                .motivo(motivo)
                .mascota(mascota)
                .veterinario(usuario)
                .build();

        Long citaId = 1L;
        when(citaService.actualizarEstadoCita(any(), any())).thenReturn(cita);
        mockMvc.perform(
                        put("/api/citas/{id}/estado", citaId)
                                .with(csrf())
                                .param("estado", "COMPLETA")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETA"))
                .andExpect(jsonPath("$.nombreMascota").value("someNombreMascota"));
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    public void putAppointment_invalid() throws Exception {
        Long citaId = 1L;
        when(citaService.actualizarEstadoCita(any(), any())).thenThrow(new IllegalArgumentException("Estado no valido"));
        mockMvc.perform(
                        put("/api/citas/{id}/estado", citaId)
                                .with(csrf())
                                .param("estado", "COMPLETO")
                )
                .andExpect(status().is4xxClientError());
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    public void cancelAppointment_valid() throws Exception {
        Long citaId = 1L;
        mockMvc.perform(delete("/api/citas/{id}", citaId)
                .with(csrf()))
                .andExpect(status().isNoContent());
        verify(citaService, times(1)).cancelarCita(citaId);
    }
    @Test
    @WithMockUser
    public void cancelAppointment_invalid() throws Exception {
        Long citaId = 1L;
        mockMvc.perform(delete("/api/citas/{id}", citaId)
                        .with(csrf()))
                .andExpect(status().isForbidden());
        verify(citaService, never()).cancelarCita(citaId);
    }
    @Test
    @WithMockUser
    public void getAppointmentByPet_valid() throws Exception {
        Long mascotaId = 1L;
        new Mascota();
        Mascota mascota = Mascota.builder().id(mascotaId).build();
        new Cita();
        Cita cita =  Cita.builder().id(1L).mascota(mascota).build();
        when(citaService.listarCitasPorMascota(any())).thenReturn(Collections.singletonList(cita));
        mockMvc.perform(
                get("/api/citas/mascota/{id}", mascotaId)
                        .with(csrf())
        )
        .andExpect(status().isOk());
    }
    @Test
    @WithMockUser
    public void getAppointmentByPet_invalid() throws Exception {
        Long mascotaId = 1L;
        when(citaService.listarCitasPorMascota(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(
                        get("/api/citas/mascota/{id}", mascotaId)
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));
    }
    @Test
    @WithMockUser
    public void getAppointmentByVet_valid() throws Exception {
        Long veterinarioId = 1L;
        new Usuario();
        Usuario user = Usuario.builder().id(veterinarioId).rol(Rol.VETERINARIO).build();
        new Cita();
        Cita cita =  Cita.builder().id(1L).veterinario(user).build();
        when(citaService.listarCitasPorVeterinario(veterinarioId)).thenReturn(Collections.singletonList(cita));
        mockMvc.perform(
                        get("/api/citas/veterinario/{id}", veterinarioId)
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        verify(citaService, times(1)).listarCitasPorVeterinario(veterinarioId);
    }
    @Test
    @WithMockUser
    public void getAppointmentByVet_invalid() throws Exception {
        Long mascotaId = 1L;
        when(citaService.listarCitasPorVeterinario(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(
                        get("/api/citas/veterinario/{id}", mascotaId)
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(0));    }
    @Test
    @WithMockUser
    public void getAppointmentByRange_valid() throws Exception {
        String inicio = "2026-06-06T00:00:00";
        String finalize = "2026-06-07T00:00:00";
        new Cita();
        Cita cita1 = Cita.builder().id(1L).fechaHora(LocalDateTime.parse(inicio)).build();
        Cita cita2 = Cita.builder().id(2L).fechaHora(LocalDateTime.parse(finalize)).build();
        when(citaService.listarCitasEntreFechas(any(), any())).thenReturn(Arrays.asList(cita1, cita2));
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .with(csrf())
                .param("inicio", inicio)
                .param("fin", finalize))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }
    @Test
    @WithMockUser
    public void getAppointmentByRange_wrongTyping() throws Exception {
        String inicio = "not-a-date";
        String finalize = "2026-06-07T00:00:00";
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .with(csrf())
                        .param("inicio", inicio)
                        .param("fin", finalize))
                .andExpect(status().isBadRequest());
        verify(citaService, never()).listarCitasEntreFechas(any(), any());
    }
    @Test
    @WithMockUser
    public void getAppointmentByRange_wrongRange_equals() throws Exception {
        String inicio = "2026-06-06T00:00:00";
        String finalize = "2026-06-06T00:00:00";
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .with(csrf())
                        .param("inicio", inicio)
                        .param("fin", finalize))
                .andExpect(status().isBadRequest());
        verify(citaService, never()).listarCitasEntreFechas(any(), any());
    }
    @Test
    @WithMockUser
    public void getAppointmentByRange_wrongRange_negative() throws Exception {
        String inicio = "2026-06-06T00:00:00";
        String finalize = "2026-06-05T00:00:00";
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .with(csrf())
                        .param("inicio", inicio)
                        .param("fin", finalize))
                .andExpect(status().isBadRequest());
        verify(citaService, never()).listarCitasEntreFechas(any(), any());
    }
    @Test
    @WithMockUser
    public void getAppointmentByRange_emptyResult() throws Exception {
        String inicio = "2026-06-06T00:00:00";
        String finalize = "2026-06-07T00:00:00";
        when(citaService.listarCitasEntreFechas(any(), any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .with(csrf())
                        .param("inicio", inicio)
                        .param("fin", finalize))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
    @Test
    @WithMockUser
    public void agendarCita_malformedDate_returns400() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .param("mascotaId", "1")
                        .param("veterinarioId", "1")
                        .param("fechaHora", "not-a-date")
                        .param("motivo", "motivo"))
                .andExpect(status().isBadRequest());
        verify(citaService, never()).agendarCita(any(), any(), any(), any(), any());
    }
    @Test
    @WithMockUser
    public void agendarCita_entityNotFound_returns400() throws Exception {
        when(citaService.agendarCita(any(), any(), any(), any(), any()))
                .thenThrow(new jakarta.persistence.EntityNotFoundException("Mascota no encontrada"));
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .param("mascotaId", "1")
                        .param("veterinarioId", "1")
                        .param("fechaHora", LocalDateTime.now().plusDays(1).toString())
                        .param("motivo", "motivo"))
                .andExpect(status().isBadRequest());
    }
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void putAppointment_asVeterinario_valid() throws Exception {
        String motivo = "someMotivo";
        Mascota mascota = Mascota.builder().id(1L).nombre("someNombreMascota").build();
        Usuario usuario = Usuario.builder().nombre("someNombreVeterinario").rol(Rol.VETERINARIO).build();
        Cita cita = Cita.builder()
                .id(1L)
                .fechaHora(LocalDateTime.now())
                .estado(AppointmentStatus.COMPLETA)
                .motivo(motivo)
                .mascota(mascota)
                .veterinario(usuario)
                .build();
        when(citaService.actualizarEstadoCita(any(), any())).thenReturn(cita);
        mockMvc.perform(put("/api/citas/{id}/estado", 1L)
                        .with(csrf())
                        .param("estado", "COMPLETA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETA"));
    }
    @Test
    @WithMockUser(roles = "VETERINARIO")
    public void cancelAppointment_asVeterinario_valid() throws Exception {
        mockMvc.perform(delete("/api/citas/{id}", 1L).with(csrf()))
                .andExpect(status().isNoContent());
        verify(citaService, times(1)).cancelarCita(1L);
    }
    @Test
    @WithMockUser(roles = "ADMIN")
    public void cancelAppointment_notFound_returns400() throws Exception {
        doThrow(new IllegalArgumentException("Cita no encontrada")).when(citaService).cancelarCita(99L);
        mockMvc.perform(delete("/api/citas/{id}", 99L).with(csrf()))
                .andExpect(status().isBadRequest());
    }
}
