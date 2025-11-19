package com.proyectosemestral.backend.controller;

import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.repositorio.CarritoRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoRepository repo;

    public CarritoController(CarritoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Carrito> listar() {
        return repo.findAll();
    }

    @PostMapping
    public Carrito agregar(@RequestBody Carrito c) {
        return repo.save(c);
    }

    @PutMapping("/{id}")
    public Carrito actualizar(@PathVariable Long id, @RequestBody Carrito c) {
        c.setId(id);
        return repo.save(c);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        repo.deleteById(id);
    }
}