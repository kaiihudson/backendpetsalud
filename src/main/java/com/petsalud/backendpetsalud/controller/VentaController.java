package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.VentaDto;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ventas")
@SecurityRequirement(name = "Bearer Authentication")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    private Link[] linksFor(VentaDto dto) {
        Link self = linkTo(methodOn(VentaController.class).obtenerVentaPorId(dto.id())).withSelfRel();
        if (dto.usuario() != null && dto.usuario().id() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(dto.usuario().id())).withRel("usuario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<VentaDto> toModel(VentaDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<VentaDto>> toCollection(List<VentaDto> dtos, Link selfLink) {
        return Hateoas.collection(dtos, selfLink, this::linksFor);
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
                    content = @Content(schema = @Schema(implementation = VentaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found, some products not found or insufficient stock"
            )
    })
    public ResponseEntity<EntityModel<VentaDto>> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        try {
            VentaDto nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
            return ResponseEntity.ok(toModel(nuevaVenta));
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
                    content = @Content(schema = @Schema(implementation = VentaDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Sale not found"
            )
    })
    public ResponseEntity<EntityModel<VentaDto>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(this::toModel)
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VentaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<VentaDto>>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<VentaDto> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        Link self = linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollection(ventas, self));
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VentaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<VentaDto>>> listarTodasLasVentas() {
        List<VentaDto> ventas = ventaService.listarTodasLasVentas();
        Link self = linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel();
        return ResponseEntity.ok(toCollection(ventas, self));
    }
}
