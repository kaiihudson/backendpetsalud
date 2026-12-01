package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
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
@RequestMapping("/api/notificaciones")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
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
                    content = @Content(schema = @Schema(implementation = Notificacion.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found"
            )
    })
    public ResponseEntity<Notificacion> enviarNotificacion(@PathVariable Long usuarioId, @RequestBody Notificacion notificacion) {
        try {
            Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
            return ResponseEntity.ok(nuevaNotificacion);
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
                    content = @Content(schema = @Schema(implementation = Notificacion.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notification not found"
            )
    })
    public ResponseEntity<Notificacion> obtenerNotificacionPorId(@PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Notificacion.class)))
    )
    public ResponseEntity<List<Notificacion>> listarNotificacionesPorUsuario(@PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId);
        return ResponseEntity.ok(notificaciones);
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Notificacion.class)))
    )
    public ResponseEntity<List<Notificacion>> listarNotificacionesNoLeidas(@PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId);
        return ResponseEntity.ok(notificaciones);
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
