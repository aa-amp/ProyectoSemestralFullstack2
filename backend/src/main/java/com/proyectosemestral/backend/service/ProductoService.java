package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;
import com.proyectosemestral.backend.repositorio.ProductoRepositorio;
import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;
import com.proyectosemestral.backend.repositorio.CarritoRepositorio;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.model.Categoria;
import com.proyectosemestral.backend.dto.CrearProductoRequest;
import com.proyectosemestral.backend.dto.ProductoDTO;
import com.proyectosemestral.backend.dto.ProductoVentasDTO;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final CarritoRepositorio carritoRepositorio;

    public ProductoService(ProductoRepositorio productoRepositorio, CategoriaRepositorio categoriaRepositorio, CarritoRepositorio carritoRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.carritoRepositorio = carritoRepositorio;
    }

    public List<ProductoDTO> listarProductos() {
        return productoRepositorio.findAllWithCategoryName();
    }

    public ProductoDTO obtenerPorId(Long id) {
        return productoRepositorio.findByIdWithCategoryName(id).orElse(null);
    }

    public Producto obtenerProductoEntity(Long id) {
        return productoRepositorio.findById(id).orElse(null);
    }

    public Producto crearProducto(CrearProductoRequest req) {
        Producto p = new Producto();
        p.setNombre(req.getNombre());
        p.setDescripcion(req.getDescripcion());
        p.setPrecio(req.getPrecio() != null ? req.getPrecio() : 0);
        p.setImg(req.getImg());
        String catId = req.getCategoriaId();
        if (catId != null && !catId.isBlank()) {
            Categoria c = categoriaRepositorio.findById(catId).orElse(null);
            p.setCategoria(c);
        } else {
            p.setCategoria(null);
        }
        if (req.getCaracteristicas() != null && !req.getCaracteristicas().isEmpty()) {
            p.setCaracteristicas(String.join(",", req.getCaracteristicas()));
        } else {
            p.setCaracteristicas(null);
        }
        return productoRepositorio.save(p);
    }

    public Producto actualizarProducto(Long id, CrearProductoRequest req) {
        Optional<Producto> opt = productoRepositorio.findById(id);
        if (opt.isEmpty()) return null;
        Producto p = opt.get();
        p.setNombre(req.getNombre());
        p.setDescripcion(req.getDescripcion());
        p.setPrecio(req.getPrecio() != null ? req.getPrecio() : p.getPrecio());
        p.setImg(req.getImg());
        String catId = req.getCategoriaId();
        if (catId != null && !catId.isBlank()) {
            Categoria c = categoriaRepositorio.findById(catId).orElse(null);
            p.setCategoria(c);
        } else {
            p.setCategoria(null);
        }
        if (req.getCaracteristicas() != null) {
            p.setCaracteristicas(req.getCaracteristicas().isEmpty() ? null : String.join(",", req.getCaracteristicas()));
        }
        return productoRepositorio.save(p);
    }

    public boolean eliminarProducto(Long id) {
        Optional<Producto> opt = productoRepositorio.findById(id);
        if (opt.isEmpty()) return false;
        productoRepositorio.delete(opt.get());
        return true;
    }

    public List<ProductoVentasDTO> obtenerProductosMasVendidos() {
        return carritoRepositorio.obtenerProductosMasVendidos();
    }
}