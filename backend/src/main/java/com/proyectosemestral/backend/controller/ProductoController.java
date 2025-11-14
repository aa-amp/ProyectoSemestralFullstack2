package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import com.proyectosemestral.backend.dto.ProductDTO;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.repositorio.ProductoRepositorio;
import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoRepositorio productoRepositorio;

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @GetMapping
    public List<ProductDTO> listar() {
        return productoRepositorio.findAllWithCategoryName();
    }

    @PostMapping
    public Producto crear(@RequestBody Producto producto) {
        if (producto.getCategoria() != null && producto.getCategoria().getId() != null) {
            var categoria = categoriaRepositorio.findById(producto.getCategoria().getId()).orElse(null);
            producto.setCategoria(categoria);
        }
        return productoRepositorio.save(producto);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        productoRepositorio.deleteById(id);
    }
}