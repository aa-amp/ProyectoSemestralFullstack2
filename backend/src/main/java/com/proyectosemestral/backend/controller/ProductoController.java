package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import com.proyectosemestral.backend.dto.ProductoDTO;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.model.Categoria;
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
    public List<ProductoDTO> listar() {
        return productoRepositorio.findAllWithCategoryName();
    }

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

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        productoRepositorio.deleteById(id);
    }
}