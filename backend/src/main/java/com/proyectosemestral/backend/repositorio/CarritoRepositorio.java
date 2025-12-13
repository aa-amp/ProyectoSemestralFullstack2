package com.proyectosemestral.backend.repositorio;

import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.dto.ProductoVentasDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CarritoRepositorio extends JpaRepository<Carrito, Long> {
    List<Carrito> findByUsuarioEmailAndFechaCompraIsNull(String usuarioEmail);

    @Query("select c from Carrito c join fetch c.producto p where c.usuarioEmail = :usuarioEmail and c.fechaCompra is null")
    List<Carrito> findByUsuarioEmailAndFechaCompraIsNullWithProducto(@Param("usuarioEmail") String usuarioEmail);

    Optional<Carrito> findByIdAndUsuarioEmail(Long id, String usuarioEmail);

    void deleteByUsuarioEmail(String usuarioEmail);

    Optional<Carrito> findByUsuarioEmailAndProducto_IdAndFechaCompraIsNull(String usuarioEmail, Long productoId);

    @Query("SELECT new com.proyectosemestral.backend.dto.ProductoVentasDTO(p.nombre, SUM(c.cantidad)) FROM Carrito c JOIN c.producto p GROUP BY p.nombre ORDER BY SUM(c.cantidad) DESC")
    List<ProductoVentasDTO> obtenerProductosMasVendidos();
}