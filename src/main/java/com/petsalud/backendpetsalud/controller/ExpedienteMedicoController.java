package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.ExpedienteMedicoDto;
import com.petsalud.backendpetsalud.dto.request.ExpedienteMedicoRequest;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@SecurityRequirement(name = "Bearer Authentication")
public class ExpedienteMedicoController {

    private final ExpedienteMedicoService expedienteMedicoService;

    public ExpedienteMedicoController(ExpedienteMedicoService expedienteMedicoService) {
        this.expedienteMedicoService = expedienteMedicoService;
    }

    private ExpedienteMedicoDto toDto(ExpedienteMedico registro) {
        Long mascotaId = registro.getMascota() != null ? registro.getMascota().getId() : null;
        Long veterinarioId = registro.getVeterinario() != null ? registro.getVeterinario().getId() : null;
        return new ExpedienteMedicoDto(
                registro.getId(),
                registro.getFecha(),
                registro.getDescripcion(),
                registro.getDiagnostico(),
                registro.getTratamiento(),
                mascotaId,
                veterinarioId
        );
    }

    private Link[] linksFor(ExpedienteMedicoDto dto) {
        Link self = linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(dto.id())).withSelfRel();
        if (dto.mascotaId() != null && dto.veterinarioId() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(dto.mascotaId())).withRel("mascota"),
                    linkTo(methodOn(VeterinarioController.class).getVeterinario(dto.veterinarioId())).withRel("veterinario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<ExpedienteMedicoDto> toModel(ExpedienteMedicoDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<ExpedienteMedicoDto>> toCollection(List<ExpedienteMedicoDto> dtos, Long mascotaId) {
        Link self = linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel();
        return Hateoas.collection(dtos, self, this::linksFor);
    }

    private ExpedienteMedico toEntity(ExpedienteMedicoRequest request) {
        ExpedienteMedico registro = new ExpedienteMedico();
        registro.setDescripcion(request.descripcion());
        registro.setDiagnostico(request.diagnostico());
        registro.setTratamiento(request.tratamiento());
        return registro;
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
                    content = @Content(schema = @Schema(implementation = ExpedienteMedicoDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: pet or veterinarian not found"
            )
    })
    public ResponseEntity<EntityModel<ExpedienteMedicoDto>> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedicoRequest request) {
        try {
            ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, toEntity(request));
            return ResponseEntity.ok(toModel(toDto(nuevoRegistro)));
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
                    content = @Content(schema = @Schema(implementation = ExpedienteMedicoDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Medical record not found"
            )
    })
    public ResponseEntity<EntityModel<ExpedienteMedicoDto>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(this::toDto)
                .map(this::toModel)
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExpedienteMedicoDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedicoDto>>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<ExpedienteMedicoDto> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(toCollection(registros, mascotaId));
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
