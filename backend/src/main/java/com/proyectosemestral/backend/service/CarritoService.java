package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.repositorio.CarritoRepositorio;
import com.proyectosemestral.backend.model.Producto;

@Service
public class CarritoService {

    private final CarritoRepositorio carritoRepositorio;

    public CarritoService(CarritoRepositorio carritoRepositorio) {
        this.carritoRepositorio = carritoRepositorio;
    }

    @Transactional
    public Carrito agregarItem(String usuarioEmail, Long productoId, Integer cantidad, Producto producto) {
        Carrito c = new Carrito();
        c.setUsuarioEmail(usuarioEmail);
        c.setProducto(producto);
        c.setCantidad(cantidad == null ? 1 : cantidad);
        c.setFechaCompra(null);
        return carritoRepositorio.save(c);
    }

    public List<Carrito> obtenerPorUsuario(String usuarioEmail) {
        return carritoRepositorio.findByUsuarioEmailAndFechaCompraIsNullWithProducto(usuarioEmail);
    }

    @Transactional
    public List<Carrito> checkout(String usuarioEmail) {
        List<Carrito> items = carritoRepositorio.findByUsuarioEmailAndFechaCompraIsNull(usuarioEmail);
        LocalDate hoy = LocalDate.now();
        for (Carrito c : items) {
            c.setFechaCompra(hoy);
            carritoRepositorio.save(c);
        }
        return items;
    }

    @Transactional
    public List<Carrito> vaciarCarrito(String usuarioEmail) {
        carritoRepositorio.deleteByUsuarioEmail(usuarioEmail);
        return List.of();
    }

    @Transactional
    public List<Carrito> decrementarItem(Long carritoId, String usuarioEmail) {
        Optional<Carrito> maybe = carritoRepositorio.findByIdAndUsuarioEmail(carritoId, usuarioEmail);
        if (maybe.isPresent()) {
            Carrito c = maybe.get();
            int nueva = (c.getCantidad() == null ? 1 : c.getCantidad()) - 1;
            if (nueva <= 0) {
                carritoRepositorio.deleteById(c.getId());
            } else {
                c.setCantidad(nueva);
                carritoRepositorio.save(c);
            }
        }
        return carritoRepositorio.findByUsuarioEmailAndFechaCompraIsNullWithProducto(usuarioEmail);
    }

    @Transactional
    public List<Carrito> eliminarItem(Long carritoId, String usuarioEmail) {
        Optional<Carrito> maybe = carritoRepositorio.findByIdAndUsuarioEmail(carritoId, usuarioEmail);
        maybe.ifPresent(c -> carritoRepositorio.deleteById(c.getId()));
        return carritoRepositorio.findByUsuarioEmailAndFechaCompraIsNullWithProducto(usuarioEmail);
    }
}