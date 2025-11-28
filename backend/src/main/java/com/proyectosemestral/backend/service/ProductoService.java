package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;

import com.proyectosemestral.backend.repositorio.ProductoRepositorio;
import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.model.Categoria;
import com.proyectosemestral.backend.dto.CrearProductoRequest;
import com.proyectosemestral.backend.dto.ProductoDTO;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public ProductoService(ProductoRepositorio productoRepositorio, CategoriaRepositorio categoriaRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    public List<ProductoDTO> listarProductos() {
        return productoRepositorio.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ProductoDTO obtenerPorId(Long id) {
        Optional<Producto> opt = productoRepositorio.findById(id);
        return opt.map(this::toDto).orElse(null);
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

        return productoRepositorio.save(p);
    }

    public boolean eliminarProducto(Long id) {
        Optional<Producto> opt = productoRepositorio.findById(id);
        if (opt.isEmpty()) return false;
        productoRepositorio.delete(opt.get());
        return true;
    }

    private ProductoDTO toDto(Producto p) {
        String categoriaId = null;
        String categoriaNombre = null;
        Categoria c = p.getCategoria();
        if (c != null) {
            categoriaId = c.getId();
            categoriaNombre = c.getNombre();
        }
        return new ProductoDTO(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getImg(),
                categoriaId,
                categoriaNombre
        );
    }
}