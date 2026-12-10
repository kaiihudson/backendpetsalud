package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.CitaDto;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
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
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@SecurityRequirement(name = "Bearer Authentication")
public class CitaController {

    @Autowired
    private CitaService citaService;

    private CitaDto translateToDto(Cita cita) {
        Long mascotaId = cita.getMascota() != null ? cita.getMascota().getId() : null;
        Long veterinarioId = cita.getVeterinario() != null ? cita.getVeterinario().getId() : null;
        String nombreMascota = cita.getMascota() != null ? cita.getMascota().getNombre() : null;
        String nombreVeterinario = cita.getVeterinario() != null ? cita.getVeterinario().getNombre() : null;
        String fechaHora = cita.getFechaHora() != null ? cita.getFechaHora().toString() : null;
        String estado = cita.getEstado() != null ? cita.getEstado().name() : null;
        return new CitaDto(
                cita.getId(),
                fechaHora,
                estado,
                cita.getMotivo(),
                mascotaId,
                veterinarioId,
                nombreMascota,
                nombreVeterinario
        );
    }

    private Link[] linksFor(CitaDto dto) {
        Link self = linkTo(methodOn(CitaController.class).obtenerCitaPorId(dto.id())).withSelfRel();
        if (dto.mascotaId() != null && dto.veterinarioId() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(dto.mascotaId())).withRel("mascota"),
                    linkTo(methodOn(VeterinarioController.class).getVeterinario(dto.veterinarioId())).withRel("veterinario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<CitaDto> toModel(CitaDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<CitaDto>> toCollection(List<CitaDto> dtos, Link selfLink) {
        return Hateoas.collection(dtos, selfLink, this::linksFor);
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
            return ResponseEntity.ok(toModel(translateToDto(nuevaCita)));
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
    public ResponseEntity<EntityModel<CitaDto>> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(this::translateToDto)
                .map(this::toModel)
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
    public ResponseEntity<EntityModel<CitaDto>> actualizarEstadoCita(@PathVariable Long id, @RequestParam String estado) {
        try {
            Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
            return ResponseEntity.ok(toModel(translateToDto(citaActualizada)));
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CitaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<CitaDto>>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<CitaDto> citas = citaService.listarCitasPorMascota(mascotaId)
                .stream()
                .map(this::translateToDto)
                .toList();
        Link self = linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel();
        return ResponseEntity.ok(toCollection(citas, self));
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CitaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<CitaDto>>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<CitaDto> citas = citaService.listarCitasPorVeterinario(veterinarioId)
                .stream()
                .map(this::translateToDto)
                .toList();
        Link self = linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel();
        return ResponseEntity.ok(toCollection(citas, self));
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
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CitaDto.class)))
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
            List<CitaDto> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed)
                    .stream()
                    .map(this::translateToDto)
                    .toList();
            Link self = linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel();
            return ResponseEntity.ok(toCollection(citas, self));
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Collections.singletonList(ex.getMessage()));
        }
    }
}
