package com.proyectosemestral.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.proyectosemestral.backend.model.Categoria;
import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepositorio.findAll();
    }

    @PostMapping
    public Categoria crear(@RequestBody Categoria categoria) {
        return categoriaRepositorio.save(categoria);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable String id) {
        categoriaRepositorio.deleteById(id);
    }
}