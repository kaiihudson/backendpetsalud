package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.CitaDto;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/citas")
@SecurityRequirement(name = "Bearer Authentication")
public class CitaController {

    @Autowired
    private CitaService citaService;

    private CitaDto translateToDTO(Cita cita) {
        return new CitaDto(
                cita.getId(),
                cita.getFechaHora().toString(),
                cita.getEstado().name(),
                cita.getMotivo(),
                cita.getMascota().getNombre(),
                cita.getVeterinario().getNombre()
        );
    }

    // Intentionally no @PreAuthorize: any authenticated user may schedule an appointment.
    // Ownership is enforced downstream in CitaServiceImpl.agendarCita via checkForPet.
    @PostMapping
    @Operation(
            operationId = "agendarCita",
            tags = "Cita",
            description = "Schedule a new appointment for a pet with a veterinarian"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment scheduled successfully",
                    content = @Content(schema = @Schema(implementation = CitaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: invalid date format, date in the past, invalid schedule or pet/veterinarian not found"
            )
    })
    public ResponseEntity<?> agendarCita(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestParam String fechaHora, // Formato ISO 8601
            @RequestParam String motivo) {
        String username = userDetails.getUsername();
        try {
            LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
            Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo, username);
            return ResponseEntity.ok(translateToDTO(nuevaCita));
        } catch (DateTimeParseException | IllegalArgumentException | EntityNotFoundException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerCitaPorId",
            tags = "Cita",
            description = "Get an appointment by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment found",
                    content = @Content(schema = @Schema(implementation = CitaDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Appointment not found"
            )
    })
    public ResponseEntity<CitaDto> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(this::translateToDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @PutMapping("/{id}/estado")
    @Operation(
            operationId = "actualizarEstadoCita",
            tags = "Cita",
            description = "Update the status of an existing appointment"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment status updated successfully",
                    content = @Content(schema = @Schema(implementation = CitaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: invalid status or appointment not found"
            )
    })
    public ResponseEntity<CitaDto> actualizarEstadoCita(@PathVariable Long id, @RequestParam String estado) {
        try {
            Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
            return ResponseEntity.ok(translateToDTO(citaActualizada));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'VETERINARIO')")
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "cancelarCita",
            tags = "Cita",
            description = "Cancel an existing appointment"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Appointment cancelled successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: appointment not found"
            )
    })
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        try {
            citaService.cancelarCita(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(
            operationId = "listarCitasPorMascota",
            tags = "Cita",
            description = "List all appointments for a specific pet"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Appointments retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Cita.class)))
    )
    public ResponseEntity<List<Cita>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(
            operationId = "listarCitasPorVeterinario",
            tags = "Cita",
            description = "List all appointments for a specific veterinarian"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Appointments retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Cita.class)))
    )
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @GetMapping("/entre-fechas")
    @Operation(
            operationId = "listarCitasEntreFechas",
            tags = "Cita",
            description = "List all appointments within a date range (ISO 8601 format)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointments retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Cita.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: invalid date format or invalid date range"
            )
    })
    public ResponseEntity<?> listarCitasEntreFechas(
            @RequestParam String inicio,
            @RequestParam String fin) {
        try {
            LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
            LocalDateTime finParsed = LocalDateTime.parse(fin);
            if (inicioParsed.equals(finParsed) || inicioParsed.isAfter(finParsed)) {
                throw new IllegalArgumentException("El rango entregado no es valido");
            }
            List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
            return ResponseEntity.ok(citas);
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Collections.singletonList(ex.getMessage()));
        }
    }
}
