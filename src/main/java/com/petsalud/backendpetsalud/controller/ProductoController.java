package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.response.ProductoDto;
import com.petsalud.backendpetsalud.dto.request.ProductoRequest;
import com.petsalud.backendpetsalud.entity.ProductCategory;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.hateoas.Hateoas;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@SecurityRequirement(name = "Bearer Authentication")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    private ProductoDto toDto(Producto producto) {
        Long proveedorId = producto.getProveedor() != null ? producto.getProveedor().getId() : null;
        String categoria = producto.getCategoria() != null ? producto.getCategoria().toString() : null;
        return new ProductoDto(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                categoria,
                proveedorId
        );
    }

    private Link[] linksFor(ProductoDto dto) {
        return new Link[]{
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(dto.id())).withSelfRel()
        };
    }

    private EntityModel<ProductoDto> toModel(ProductoDto dto) {
        return Hateoas.model(dto, linksFor(dto));
    }

    private CollectionModel<EntityModel<ProductoDto>> toCollection(List<ProductoDto> dtos, Link selfLink) {
        return Hateoas.collection(dtos, selfLink, this::linksFor);
    }

    private Producto toEntity(ProductoRequest request) {
        Producto producto = new Producto();
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        if (request.categoria() != null) {
            producto.setCategoria(ProductCategory.valueOf(request.categoria().toUpperCase()));
        }
        return producto;
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @PostMapping
    @Operation(
            operationId = "agregarProducto",
            tags = "Producto",
            description = "Add a new product to the inventory"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product added successfully",
                    content = @Content(schema = @Schema(implementation = ProductoDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: product with the same name already exists"
            )
    })
    public ResponseEntity<EntityModel<ProductoDto>> agregarProducto(@RequestBody ProductoRequest request) {
        try {
            Producto nuevoProducto = productoService.agregarProducto(toEntity(request));
            return ResponseEntity.ok(toModel(toDto(nuevoProducto)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(
            operationId = "obtenerProductoPorId",
            tags = "Producto",
            description = "Get a product by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product found",
                    content = @Content(schema = @Schema(implementation = ProductoDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    public ResponseEntity<EntityModel<ProductoDto>> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(this::toDto)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @PutMapping("/{id}")
    @Operation(
            operationId = "actualizarProducto",
            tags = "Producto",
            description = "Update an existing product's information"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductoDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: product not found"
            )
    })
    public ResponseEntity<EntityModel<ProductoDto>> actualizarProducto(@PathVariable Long id, @RequestBody ProductoRequest request) {
        try {
            Producto productoActualizado = productoService.actualizarProducto(id, toEntity(request));
            return ResponseEntity.ok(toModel(toDto(productoActualizado)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','VETERINARIO')")
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "eliminarProducto",
            tags = "Producto",
            description = "Delete a product by its ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Product deleted successfully"
    )
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(
            operationId = "listarProductos",
            tags = "Producto",
            description = "List all products in the inventory"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Products retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductoDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<ProductoDto>>> listarProductos() {
        List<ProductoDto> productos = productoService.listarProductos()
                .stream()
                .map(this::toDto)
                .toList();
        Link self = linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel();
        return ResponseEntity.ok(toCollection(productos, self));
    }

    @GetMapping("/categoria")
    @Operation(
            operationId = "listarProductosPorCategoria",
            tags = "Producto",
            description = "List all products belonging to a specific category"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Products retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductoDto.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: invalid category"
            )
    })
    public ResponseEntity<CollectionModel<EntityModel<ProductoDto>>> listarProductosPorCategoria(@RequestParam String categoria) {
        try {
            List<ProductoDto> productos = productoService.listarProductosPorCategoria(categoria)
                    .stream()
                    .map(this::toDto)
                    .toList();
            Link self = linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel();
            return ResponseEntity.ok(toCollection(productos, self));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stock-bajo")
    @Operation(
            operationId = "listarProductosConStockBajo",
            tags = "Producto",
            description = "List all products with stock below the given threshold"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Products retrieved successfully",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProductoDto.class)))
    )
    public ResponseEntity<CollectionModel<EntityModel<ProductoDto>>> listarProductosConStockBajo(@RequestParam Integer cantidad) {
        List<ProductoDto> productos = productoService.listarProductosConStockBajo(cantidad)
                .stream()
                .map(this::toDto)
                .toList();
        Link self = linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel();
        return ResponseEntity.ok(toCollection(productos, self));
    }
}
