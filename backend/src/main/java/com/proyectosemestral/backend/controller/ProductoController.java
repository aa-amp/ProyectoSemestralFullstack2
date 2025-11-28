package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import java.net.URI;
import java.util.List;

import com.proyectosemestral.backend.service.ProductoService;
import com.proyectosemestral.backend.dto.CrearProductoRequest;
import com.proyectosemestral.backend.dto.ProductoDTO;
import com.proyectosemestral.backend.model.Producto;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoDTO> listar() {
        return productoService.listarProductos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtenerPorId(@PathVariable Long id) {
        ProductoDTO dto = productoService.obtenerPorId(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> crear(@RequestBody CrearProductoRequest req) {
        Producto p = productoService.crearProducto(req);
        ProductoDTO dto = productoService.obtenerPorId(p.getId());
        return ResponseEntity.created(URI.create("/api/productos/" + p.getId())).body(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable Long id, @RequestBody CrearProductoRequest req) {
        Producto actualizado = productoService.actualizarProducto(id, req);
        if (actualizado == null) return ResponseEntity.notFound().build();
        ProductoDTO dto = productoService.obtenerPorId(actualizado.getId());
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boolean ok = productoService.eliminarProducto(id);
        if (!ok) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}