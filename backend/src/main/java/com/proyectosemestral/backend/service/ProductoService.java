package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;
import com.proyectosemestral.backend.repositorio.ProductoRepositorio;
import com.proyectosemestral.backend.repositorio.CategoriaRepositorio;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.model.Categoria;
import com.proyectosemestral.backend.dto.CrearProductoRequest;
import com.proyectosemestral.backend.dto.ProductoDTO;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public ProductoService(ProductoRepositorio productoRepositorio, CategoriaRepositorio categoriaRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    public List<ProductoDTO> listarProductos() {
        return productoRepositorio.findAllWithCategoryName();
    }

    public Producto crearProducto(CrearProductoRequest req) {
        Producto p = new Producto();
        p.setNombre(req.nombre);
        p.setDescripcion(req.descripcion);
        p.setPrecio(req.precio);
        p.setImg(req.img);
        if (req.categoriaId != null) {
            Categoria c = categoriaRepositorio.findById(req.categoriaId).orElse(null);
            p.setCategoria(c);
        }
        return productoRepositorio.save(p);
    }
}