package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.NotificacionDto;
import com.petsalud.backendpetsalud.dto.request.NotificacionRequest;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.NotificacionService;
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
@RequestMapping("/api/notificaciones")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    private NotificacionDto toDto(Notificacion notificacion) {
        Long usuarioId = notificacion.getUsuario() != null ? notificacion.getUsuario().getId() : null;
        return new NotificacionDto(
                notificacion.getId(),
                notificacion.getMensaje(),
                notificacion.getTipo(),
                notificacion.getFecha(),
                notificacion.getLeida(),
                usuarioId
        );
    }

    private Link[] linksFor(NotificacionDto dto) {
        Link self = linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(dto.id())).withSelfRel();
        if (dto.usuarioId() != null) {
            return new Link[]{
                    self,
                    linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(dto.usuarioId())).withRel("usuario")
            };
        }
        return new Link[]{self};
    }

    private EntityModel<NotificacionDto> toModel(NotificacionDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<NotificacionDto>> toCollection(List<NotificacionDto> dtos, Link selfLink) {
        return Hateoas.collection(dtos, selfLink, this::linksFor);
    }

    private Notificacion toEntity(NotificacionRequest request) {
        Notificacion notificacion = new Notificacion();
        notificacion.setMensaje(request.mensaje());
        notificacion.setTipo(request.tipo());
        return notificacion;
    }

    @PostMapping("/usuario/{usuarioId}")
    @Operation(
            operationId = "enviarNotificacion",
            tags = "Notificacion",
            description = "Send a new notification to a specific user"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Notification sent successfully",
                    content = @Content(schema = @Schema(implementation = NotificacionDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found"
            )
    })
    public ResponseEntity<EntityModel<NotificacionDto>> enviarNotificacion(@PathVariable Long usuarioId, @RequestBody NotificacionRequest request) {
        try {
            Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, toEntity(request));
            return ResponseEntity.ok(toModel(toDto(nuevaNotificacion)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerNotificacionPorId",
            tags = "Notificacion",
            description = "Get a notification by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Notification found",
                    content = @Content(schema = @Schema(implementation = NotificacionDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notification not found"
            )
    })
    public ResponseEntity<EntityModel<NotificacionDto>> obtenerNotificacionPorId(@PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(this::toDto)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            operationId = "listarNotificacionesPorUsuario",
            tags = "Notificacion",
            description = "List all notifications for a specific user"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Notifications retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotificacionDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<NotificacionDto>>> listarNotificacionesPorUsuario(@PathVariable Long usuarioId) {
        List<NotificacionDto> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId)
                .stream()
                .map(this::toDto)
                .toList();
        Link self = linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollection(notificaciones, self));
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @Operation(
            operationId = "listarNotificacionesNoLeidas",
            tags = "Notificacion",
            description = "List all unread notifications for a specific user"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Unread notifications retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotificacionDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<NotificacionDto>>> listarNotificacionesNoLeidas(@PathVariable Long usuarioId) {
        List<NotificacionDto> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId)
                .stream()
                .map(this::toDto)
                .toList();
        Link self = linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollection(notificaciones, self));
    }

    @PutMapping("/{id}/leida")
    @Operation(
            operationId = "marcarNotificacionComoLeida",
            tags = "Notificacion",
            description = "Mark a notification as read"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Notification marked as read successfully"
    )
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(
            operationId = "eliminarNotificacion",
            tags = "Notificacion",
            description = "Delete a notification by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Notification deleted successfully"
    )
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}
