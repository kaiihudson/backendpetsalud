package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.MascotaDto;
import com.petsalud.backendpetsalud.dto.request.MascotaRequest;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@SecurityRequirement(name = "Bearer Authentication")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    private MascotaDto toDto(Mascota mascota) {
        Long propietarioId = mascota.getPropietario() != null ? mascota.getPropietario().getId() : null;
        return new MascotaDto(
                mascota.getId(),
                mascota.getNombre(),
                mascota.getEspecie(),
                mascota.getRaza(),
                mascota.getFechaNacimiento(),
                mascota.getSexo(),
                propietarioId
        );
    }

    private Link[] linksFor(MascotaDto dto) {
        Link self = linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(dto.id())).withSelfRel();
        if (dto.propietarioId() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(dto.propietarioId())).withRel("propietario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<MascotaDto> toModel(MascotaDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<MascotaDto>> toCollection(List<MascotaDto> dtos, Long propietarioId) {
        Link self = linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel();
        return Hateoas.collection(dtos, self, this::linksFor);
    }

    private Mascota toEntity(MascotaRequest request) {
        Mascota mascota = new Mascota();
        mascota.setNombre(request.nombre());
        mascota.setEspecie(request.especie());
        mascota.setRaza(request.raza());
        mascota.setFechaNacimiento(request.fechaNacimiento());
        mascota.setSexo(request.sexo());
        return mascota;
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
                    content = @Content(schema = @Schema(implementation = MascotaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: owner not found"
            )
    })
    public ResponseEntity<EntityModel<MascotaDto>> registrarMascota(@PathVariable Long propietarioId, @RequestBody MascotaRequest request) {
        try {
            Mascota nuevaMascota = mascotaService.registrarMascota(toEntity(request), propietarioId);
            return ResponseEntity.ok(toModel(toDto(nuevaMascota)));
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
                    content = @Content(schema = @Schema(implementation = MascotaDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pet not found"
            )
    })
    public ResponseEntity<EntityModel<MascotaDto>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(this::toDto)
                .map(this::toModel)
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
                    content = @Content(schema = @Schema(implementation = MascotaDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: pet not found"
            )
    })
    public ResponseEntity<EntityModel<MascotaDto>> actualizarMascota(@PathVariable Long id, @RequestBody MascotaRequest request) {
        try {
            Mascota mascotaActualizada = mascotaService.actualizarMascota(id, toEntity(request));
            return ResponseEntity.ok(toModel(toDto(mascotaActualizada)));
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = MascotaDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<MascotaDto>>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<MascotaDto> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(toCollection(mascotas, propietarioId));
    }
}
