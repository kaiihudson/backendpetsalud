package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/mascotas")
@SecurityRequirement(name = "Bearer Authentication")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @PostMapping("/propietario/{propietarioId}")
    @Operation(
            operationId = "registrarMascota",
            tags = "Mascota",
            description = "Register a new pet for a specific owner"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pet registered successfully",
                    content = @Content(schema = @Schema(implementation = Mascota.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: owner not found"
            )
    })
    public ResponseEntity<Mascota> registrarMascota(@PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        try {
            Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
            return ResponseEntity.ok(nuevaMascota);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerMascotaPorId",
            tags = "Mascota",
            description = "Get a pet by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pet found",
                    content = @Content(schema = @Schema(implementation = Mascota.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pet not found"
            )
    })
    public ResponseEntity<Mascota> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('VETERINARIO')")
    @PutMapping("/{id}")
    @Operation(
            operationId = "actualizarMascota",
            tags = "Mascota",
            description = "Update an existing pet's information"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pet updated successfully",
                    content = @Content(schema = @Schema(implementation = Mascota.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: pet not found"
            )
    })
    public ResponseEntity<Mascota> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        try {
            Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
            return ResponseEntity.ok(mascotaActualizada);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PreAuthorize("hasRole('VETERINARIO')")
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "eliminarMascota",
            tags = "Mascota",
            description = "Delete a pet by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Pet deleted successfully"
    )
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('VETERINARIO')")
    @GetMapping("/propietario/{propietarioId}")
    @Operation(
            operationId = "listarMascotasPorPropietario",
            tags = "Mascota",
            description = "List all pets belonging to a specific owner"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Pets retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Mascota.class)))
    )
    public ResponseEntity<List<Mascota>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(mascotas);
    }
}
