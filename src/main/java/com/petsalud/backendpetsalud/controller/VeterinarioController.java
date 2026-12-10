package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.request.TurnoRequest;
import com.petsalud.backendpetsalud.dto.response.VeterinarioDto;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.VeterinarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/veterinario")
@SecurityRequirement(name = "Bearer Authentication")
public class VeterinarioController {
    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    private EntityModel<VeterinarioDto> toModel(VeterinarioDto dto) {
        Link self = linkTo(methodOn(VeterinarioController.class).getVeterinario(dto.id())).withSelfRel();
        return Hateoas.model(dto, self);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'VETERINARIO')")
    @GetMapping("/{id}")
    @Operation(
            operationId = "getVeterinarioDetails",
            tags = "Veterinario",
            description = "Get information about the Veterinario entity, with specific info about its shift operations"
    )
    @ApiResponse(
            responseCode = "200",
            content = @Content(
                    schema = @Schema(implementation = VeterinarioDto.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Bad request: Veterinario not found"
    )
    public ResponseEntity<?> getVeterinario(@PathVariable Long id) {
        try {
            VeterinarioDto veterinario = veterinarioService.getVeterinarioById(id);
            return ResponseEntity.ok(toModel(veterinario));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'VETERINARIO')")
    @PutMapping("/turnos/{id}")
    @Operation(
            operationId = "setVeterinarioShift",
            tags = "Veterinario",
            description = "Set information about the Veterinario entity, integrating the shift details for a specific Veterinario, with default values being NOON and MIDNIGHT"
    )
    @ApiResponse(
            responseCode = "200",
            content = @Content(
                    schema = @Schema(implementation = VeterinarioDto.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Bad request: invalid time format (expected HH:mm), invalid shift values or Veterinario not found"
    )
    public ResponseEntity<?> setTurnoOnVeterinario(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id, @RequestBody TurnoRequest turno){
        String username = userDetails.getUsername();
        try {
            LocalTime inicio = LocalTime.parse(turno.inicioTurno());
            LocalTime fim = LocalTime.parse(turno.fimTurno());
            VeterinarioDto veterinario = veterinarioService.setTurno(id, inicio, fim, username);
            return ResponseEntity.ok(toModel(veterinario));
        } catch (DateTimeParseException | IllegalArgumentException | EntityNotFoundException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }

    }
}
