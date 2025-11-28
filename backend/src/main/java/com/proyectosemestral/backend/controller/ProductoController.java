package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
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

    @PostMapping
    public ResponseEntity<Producto> crear(@RequestBody CrearProductoRequest req) {
        Producto p = productoService.crearProducto(req);
        return ResponseEntity.created(URI.create("/api/productos/" + p.getId())).body(p);
    }
}