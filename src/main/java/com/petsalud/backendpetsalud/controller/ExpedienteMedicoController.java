package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@SecurityRequirement(name = "Bearer Authentication")
public class ExpedienteMedicoController {

    private final ExpedienteMedicoService expedienteMedicoService;

    public ExpedienteMedicoController(ExpedienteMedicoService expedienteMedicoService) {
        this.expedienteMedicoService = expedienteMedicoService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @PostMapping
    @Operation(
            operationId = "agregarRegistroMedico",
            tags = "ExpedienteMedico",
            description = "Add a new medical record entry for a pet, registered by a veterinarian"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Medical record created successfully",
                    content = @Content(schema = @Schema(implementation = ExpedienteMedico.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: pet or veterinarian not found"
            )
    })
    public ResponseEntity<ExpedienteMedico> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        try {
            ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
            return ResponseEntity.ok(nuevoRegistro);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerRegistroMedicoPorId",
            tags = "ExpedienteMedico",
            description = "Get a medical record entry by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Medical record found",
                    content = @Content(schema = @Schema(implementation = ExpedienteMedico.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Medical record not found"
            )
    })
    public ResponseEntity<ExpedienteMedico> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @GetMapping("/mascota/{mascotaId}")
    @Operation(
            operationId = "listarRegistrosPorMascota",
            tags = "ExpedienteMedico",
            description = "List all medical record entries for a specific pet"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Medical records retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExpedienteMedico.class)))
    )
    public ResponseEntity<List<ExpedienteMedico>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(registros);
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "eliminarRegistroMedico",
            tags = "ExpedienteMedico",
            description = "Delete a medical record entry by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Medical record deleted successfully"
    )
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
