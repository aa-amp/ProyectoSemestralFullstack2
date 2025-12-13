package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import java.net.URI;
import java.util.List;
import com.proyectosemestral.backend.service.ProductoService;
import com.proyectosemestral.backend.dto.CrearProductoRequest;
import com.proyectosemestral.backend.dto.ProductoDTO;
import com.proyectosemestral.backend.dto.ProductoVentasDTO;
import com.proyectosemestral.backend.model.Producto;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestión de productos (CRUD)")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @Operation(summary = "Listar productos", description = "Obtiene la lista completa de productos disponibles.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente")
    })
    @GetMapping
    public List<ProductoDTO> listar() {
        return productoService.listarProductos();
    }

    @Operation(summary = "Obtener producto por ID", description = "Busca un producto específico por su identificador.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtenerPorId(@PathVariable Long id) {
        ProductoDTO dto = productoService.obtenerPorId(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Crear producto", description = "Crea un nuevo producto. Requiere rol de ADMIN.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido (requiere rol ADMIN)")
    })
    @SecurityRequirement(name = "BearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> crear(@RequestBody CrearProductoRequest req) {
        Producto p = productoService.crearProducto(req);
        ProductoDTO dto = productoService.obtenerPorId(p.getId());
        return ResponseEntity.created(URI.create("/api/productos/" + p.getId())).body(dto);
    }

    @Operation(summary = "Actualizar producto", description = "Actualiza un producto existente. Requiere rol de ADMIN.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido (requiere rol ADMIN)"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @SecurityRequirement(name = "BearerAuth")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable Long id, @RequestBody CrearProductoRequest req) {
        Producto actualizado = productoService.actualizarProducto(id, req);
        if (actualizado == null) return ResponseEntity.notFound().build();
        ProductoDTO dto = productoService.obtenerPorId(actualizado.getId());
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Eliminar producto", description = "Elimina un producto por su ID. Requiere rol de ADMIN.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido (requiere rol ADMIN)"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boolean ok = productoService.eliminarProducto(id);
        if (!ok) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Productos más vendidos", description = "Devuelve los productos más vendidos con su cantidad total.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Productos obtenidos exitosamente")
    })
    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<ProductoVentasDTO>> productosMasVendidos() {
        return ResponseEntity.ok(productoService.obtenerProductosMasVendidos());
    }
}