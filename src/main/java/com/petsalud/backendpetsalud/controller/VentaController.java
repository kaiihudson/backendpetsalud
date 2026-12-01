package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.VentaDTO;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@SecurityRequirement(name = "Bearer Authentication")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @PostMapping
    @Operation(
            operationId = "realizarVenta",
            tags = "Venta",
            description = "Register a new sale for a user with a list of product IDs"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Sale registered successfully",
                    content = @Content(schema = @Schema(implementation = VentaDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found, some products not found or insufficient stock"
            )
    })
    public ResponseEntity<VentaDTO> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        try {
            VentaDTO nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
            return ResponseEntity.ok(nuevaVenta);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerVentaPorId",
            tags = "Venta",
            description = "Get a sale by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Sale found",
                    content = @Content(schema = @Schema(implementation = VentaDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sale not found"
            )
    })
    public ResponseEntity<VentaDTO> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            operationId = "listarVentasPorUsuario",
            tags = "Venta",
            description = "List all sales for a specific user"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Sales retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VentaDTO.class)))
    )
    public ResponseEntity<List<VentaDTO>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<VentaDTO> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        return ResponseEntity.ok(ventas);
    }

    @GetMapping
    @Operation(
            operationId = "listarTodasLasVentas",
            tags = "Venta",
            description = "List all sales in the system"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Sales retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VentaDTO.class)))
    )
    public ResponseEntity<List<VentaDTO>> listarTodasLasVentas() {
        List<VentaDTO> ventas = ventaService.listarTodasLasVentas();
        return ResponseEntity.ok(ventas);
    }
}
