package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.RecompensaDto;
import com.petsalud.backendpetsalud.dto.request.RecompensaRequest;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/recompensas")
@SecurityRequirement(name = "Bearer Authentication")
public class RecompensaController {

    private final RecompensaService recompensaService;

    public RecompensaController(RecompensaService recompensaService) {
        this.recompensaService = recompensaService;
    }

    private RecompensaDto toDto(Recompensa recompensa) {
        Long usuarioId = recompensa.getUsuario() != null ? recompensa.getUsuario().getId() : null;
        return new RecompensaDto(
                recompensa.getId(),
                recompensa.getPuntos(),
                recompensa.getDescripcion(),
                recompensa.getFecha(),
                usuarioId
        );
    }

    private Link[] linksFor(RecompensaDto dto) {
        Link self = linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(dto.id())).withSelfRel();
        if (dto.usuarioId() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(dto.usuarioId())).withRel("usuario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<RecompensaDto> toModel(RecompensaDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<RecompensaDto>> toCollection(List<RecompensaDto> dtos, Link selfLink) {
        return Hateoas.collection(dtos, selfLink, this::linksFor);
    }

    private Recompensa toEntity(RecompensaRequest request) {
        Recompensa recompensa = new Recompensa();
        recompensa.setPuntos(request.puntos());
        recompensa.setDescripcion(request.descripcion());
        return recompensa;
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
                    content = @Content(schema = @Schema(implementation = RecompensaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found"
            )
    })
    public ResponseEntity<EntityModel<RecompensaDto>> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody RecompensaRequest request) {
        try {
            Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, toEntity(request));
            return ResponseEntity.ok(toModel(toDto(nuevaRecompensa)));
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
                    content = @Content(schema = @Schema(implementation = RecompensaDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reward not found"
            )
    })
    public ResponseEntity<EntityModel<RecompensaDto>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(this::toDto)
                .map(this::toModel)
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = RecompensaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<RecompensaDto>>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<RecompensaDto> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId)
                .stream()
                .map(this::toDto)
                .toList();
        Link self = linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollection(recompensas, self));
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
