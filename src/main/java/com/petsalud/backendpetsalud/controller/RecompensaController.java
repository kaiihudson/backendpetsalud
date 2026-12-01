package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@SecurityRequirement(name = "Bearer Authentication")
public class RecompensaController {

    private final RecompensaService recompensaService;

    public RecompensaController(RecompensaService recompensaService) {
        this.recompensaService = recompensaService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @PostMapping("/usuario/{usuarioId}")
    @Operation(
            operationId = "agregarRecompensa",
            tags = "Recompensa",
            description = "Add a new reward for a specific user"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Reward added successfully",
                    content = @Content(schema = @Schema(implementation = Recompensa.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found"
            )
    })
    public ResponseEntity<Recompensa> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        try {
            Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
            return ResponseEntity.ok(nuevaRecompensa);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerRecompensaPorId",
            tags = "Recompensa",
            description = "Get a reward by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Reward found",
                    content = @Content(schema = @Schema(implementation = Recompensa.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reward not found"
            )
    })
    public ResponseEntity<Recompensa> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            operationId = "listarRecompensasPorUsuario",
            tags = "Recompensa",
            description = "List all rewards for a specific user"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Rewards retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Recompensa.class)))
    )
    public ResponseEntity<List<Recompensa>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(recompensas);
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "eliminarRecompensa",
            tags = "Recompensa",
            description = "Delete a reward by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Reward deleted successfully"
    )
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
