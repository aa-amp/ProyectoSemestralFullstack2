package com.proyectosemestral.backend.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proyectosemestral.backend.model.Categoria;

public interface CategoriaRepositorio extends JpaRepository<Categoria, String> {
}