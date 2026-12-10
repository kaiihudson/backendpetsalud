package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.UsuarioDto;
import com.petsalud.backendpetsalud.dto.request.UsuarioRequest;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.UsuarioService;
import com.petsalud.backendpetsalud.service.VeterinarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import static java.time.LocalTime.MIDNIGHT;
import static java.time.LocalTime.NOON;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/usuarios")
public class  UsuarioController {

    private final UsuarioService usuarioService;
    private final VeterinarioService veterinarioService;

    public UsuarioController(UsuarioService usuarioService, VeterinarioService veterinarioService) {
        this.usuarioService = usuarioService;
        this.veterinarioService = veterinarioService;
    }

    private Link[] linksFor(UsuarioDto dto) {
        return new Link[]{
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(dto.id())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(dto.id())).withRel("mascotas")
        };
    }

    private EntityModel<UsuarioDto> toModel(UsuarioDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<UsuarioDto>> toCollection(List<UsuarioDto> dtos) {
        Link self = linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel();
        return Hateoas.collection(dtos, self, this::linksFor);
    }

    public Usuario translateRequest(UsuarioRequest usuario) {
        Usuario user = new Usuario();
        // translate dto
        user.setEmail(usuario.email());
        String password = new BCryptPasswordEncoder().encode(usuario.password());
        user.setPassword(password);
        user.setNombre(usuario.nombre());
        user.setApellido(usuario.apellido());
        user.setTelefono(usuario.telefono());
        user.setDireccion(usuario.direccion());
        user.setRol(Rol.valueOf(usuario.rol().toUpperCase()));
        user.setMascotas(new ArrayList<>());
        user.setVentas(new ArrayList<>());
        user.setNotificaciones(new ArrayList<>());
        user.setRecompensas(new ArrayList<>());
        return user;
    }

    @PostMapping("/registro")
    @Operation(
            operationId = "registro",
            tags = "Usuario",
            description = "Create user in application"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: empty email/password, forbidden role or email already registered"
            )
    })
    public ResponseEntity<String> registrarUsuario(@RequestBody UsuarioRequest usuario) {

        try {
            if (usuario.password().isEmpty() || usuario.email().isEmpty()) {
                throw new IllegalArgumentException("Email/Contraseña no válido");
            }
            if (usuario.rol().equalsIgnoreCase("admin") || usuario.rol().equalsIgnoreCase("veterinario")) {
                throw new IllegalArgumentException("Rol no permitido");
            }
                usuarioService.registrarUsuario(translateRequest(usuario));
                return ResponseEntity.status(HttpStatus.CREATED).body("CREATED");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/registro/admin")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            operationId = "registroAdmin",
            tags = "Usuario",
            description = "Create user in application as admin, allowing to create roles forbidden to normal client"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: empty email/password or invalid role"
            )
    })
    public ResponseEntity<String> registrarUsuarioAsAdmin(@RequestBody UsuarioRequest usuario) {
        try {
            if (usuario.password().isEmpty() || usuario.email().isEmpty()) {
            throw new IllegalArgumentException("Email/Contraseña no válido");
        }
            if (usuario.rol().equalsIgnoreCase("veterinario")) {
                veterinarioService.agregarVet(translateRequest(usuario), NOON, MIDNIGHT);
            } else {
                usuarioService.registrarUsuario(translateRequest(usuario));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body("CREATED");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/detalle/{id}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            operationId = "obtenerUsuarioPorId",
            tags = "Usuario",
            description = "Get a user by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = UsuarioDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    public ResponseEntity<EntityModel<UsuarioDto>> obtenerUsuarioPorId(@PathVariable Long id) {
        System.out.print("called!");
        return usuarioService.obtenerUsuarioPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/detalle/{id}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            operationId = "actualizarUsuario",
            tags = "Usuario",
            description = "Update an existing user's information"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = UsuarioDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: user not found or invalid role"
            )
    })
    public ResponseEntity<EntityModel<UsuarioDto>> actualizarUsuario(@PathVariable Long id, @RequestBody UsuarioRequest usuario) {
        try {
            UsuarioDto usuarioActualizado = usuarioService.actualizarUsuario(id, translateRequest(usuario));
            return ResponseEntity.ok(toModel(usuarioActualizado));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/detalle/{id}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            operationId = "eliminarUsuario",
            tags = "Usuario",
            description = "Delete a user by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "User deleted successfully"
    )
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('VETERINARIO')")
    @GetMapping
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            operationId = "listarUsuarios",
            tags = "Usuario",
            description = "List all users in the system"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = UsuarioDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<UsuarioDto>>> listarUsuarios() {
        List<UsuarioDto> usuarios = usuarioService.listarUsuarios();
        return ResponseEntity.ok(toCollection(usuarios));
    }
}
