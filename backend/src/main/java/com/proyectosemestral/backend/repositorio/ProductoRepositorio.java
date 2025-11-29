package com.proyectosemestral.backend.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.dto.ProductoDTO;

public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

    @Query("SELECT new com.proyectosemestral.backend.dto.ProductoDTO(p.id, p.nombre, p.descripcion, p.precio, p.img, c.id, c.nombre, p.caracteristicas) " +
           "FROM Producto p LEFT JOIN p.categoria c")
    List<ProductoDTO> findAllWithCategoryName();

    @Query("SELECT new com.proyectosemestral.backend.dto.ProductoDTO(p.id, p.nombre, p.descripcion, p.precio, p.img, c.id, c.nombre, p.caracteristicas) " +
           "FROM Producto p LEFT JOIN p.categoria c WHERE p.id = :id")
    Optional<ProductoDTO> findByIdWithCategoryName(@Param("id") Long id);
}