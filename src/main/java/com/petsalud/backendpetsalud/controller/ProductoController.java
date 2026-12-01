package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@SecurityRequirement(name = "Bearer Authentication")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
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
                    content = @Content(schema = @Schema(implementation = Producto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: product with the same name already exists"
            )
    })
    public ResponseEntity<Producto> agregarProducto(@RequestBody Producto producto) {
        try {
            Producto nuevoProducto = productoService.agregarProducto(producto);
            return ResponseEntity.ok(nuevoProducto);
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
                    content = @Content(schema = @Schema(implementation = Producto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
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
                    content = @Content(schema = @Schema(implementation = Producto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: product not found"
            )
    })
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        try {
            Producto productoActualizado = productoService.actualizarProducto(id, producto);
            return ResponseEntity.ok(productoActualizado);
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Producto.class)))
    )
    public ResponseEntity<List<Producto>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        return ResponseEntity.ok(productos);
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
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Producto.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: invalid category"
            )
    })
    public ResponseEntity<List<Producto>> listarProductosPorCategoria(@RequestParam String categoria) {
        try {
            List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
            return ResponseEntity.ok(productos);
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
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Producto.class)))
    )
    public ResponseEntity<List<Producto>> listarProductosConStockBajo(@RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        return ResponseEntity.ok(productos);
    }
}
