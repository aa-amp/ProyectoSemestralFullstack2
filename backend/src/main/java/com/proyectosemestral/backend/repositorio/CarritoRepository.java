package com.proyectosemestral.backend.repositorio;

import com.proyectosemestral.backend.model.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
}
