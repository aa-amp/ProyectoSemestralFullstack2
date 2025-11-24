package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import com.proyectosemestral.backend.dto.ProductoDTO;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.model.Categoria;
import com.proyectosemestral.backend.repositorio.ProductoRepositorio;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestión de productos de la tienda")
public class ProductoController {

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @Operation(summary = "Listar todos los productos con nombre de categoría")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado para acceder a este recurso")
    })

    @GetMapping
    public List<ProductoDTO> listar() {
        return productoRepositorio.findAllWithCategoryName();
    }

    @Operation(summary = "Crear un nuevo producto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado")
    })

    @PostMapping
    public Producto crear(@RequestBody ProductoDTO dto) {
        Categoria categoria = categoriaRepositorio.findById(dto.getCategoriaId())
            .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + dto.getCategoriaId()));

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setImg(dto.getImg());
        producto.setCategoria(categoria);

        return productoRepositorio.save(producto);
    }

    @Operation(summary = "Eliminar un producto por ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        productoRepositorio.deleteById(id);
    }
}