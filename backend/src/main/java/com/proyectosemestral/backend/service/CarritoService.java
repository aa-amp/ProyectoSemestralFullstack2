package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.proyectosemestral.backend.repositorio.CarritoRepository;
import com.proyectosemestral.backend.repositorio.ProductoRepositorio;
import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.model.Producto;
import com.proyectosemestral.backend.dto.AgregarAlCarritoRequest;
import com.proyectosemestral.backend.dto.CarritoItemResponse;
import com.proyectosemestral.backend.dto.CarritoResponse;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepositorio productoRepositorio;

    public CarritoService(CarritoRepository carritoRepository, ProductoRepositorio productoRepositorio) {
        this.carritoRepository = carritoRepository;
        this.productoRepositorio = productoRepositorio;
    }

    @Transactional
    public CarritoResponse agregarAlCarrito(AgregarAlCarritoRequest req) {
        Producto producto = productoRepositorio.findById(req.productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        List<Carrito> pendientes = carritoRepository.findByUsuarioEmailAndFechaCompraIsNull(req.usuarioEmail);
        Carrito existente = pendientes.stream()
                .filter(c -> c.getProducto() != null && c.getProducto().getId().equals(req.productoId))
                .findFirst().orElse(null);

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + (req.cantidad != null ? req.cantidad : 1));
            carritoRepository.save(existente);
        } else {
            Carrito nuevo = new Carrito();
            nuevo.setProducto(producto);
            nuevo.setUsuarioEmail(req.usuarioEmail);
            nuevo.setCantidad(req.cantidad != null ? req.cantidad : 1);
            carritoRepository.save(nuevo);
        }

        return obtenerCarrito(req.usuarioEmail);
    }

    public CarritoResponse obtenerCarrito(String usuarioEmail) {
        List<Carrito> pendientes = carritoRepository.findByUsuarioEmailAndFechaCompraIsNullWithProducto(usuarioEmail);

        List<CarritoItemResponse> items = pendientes.stream().map(c -> {
            Producto prod = c.getProducto();
            CarritoItemResponse it = new CarritoItemResponse();
            it.id = c.getId();
            it.productoId = prod != null ? prod.getId() : null;
            it.nombre = prod != null ? safeGetString(prod, new String[]{"getNombre", "getTitle", "getName"}) : null;
            it.descripcion = prod != null ? safeGetString(prod, new String[]{"getDescripcion", "getDesc", "getDescription"}) : "";
            it.img = prod != null ? safeGetString(prod, new String[]{"getImg", "getImagen", "getImage", "getImagenUrl", "getUrlImagen", "getRutaImagen"}) : "";
            it.precio = prod != null ? safeGetInt(prod, new String[]{"getPrecio", "getPrice"}) : 0;
            it.cantidad = c.getCantidad() != null ? c.getCantidad() : 1;
            it.subtotal = it.precio * it.cantidad;
            return it;
        }).collect(Collectors.toList());

        CarritoResponse resp = new CarritoResponse();
        resp.items = items;
        resp.total = items.stream().mapToInt(i -> i.subtotal).sum();
        return resp;
    }

    @Transactional
    public Object checkout(String usuarioEmail) {
        List<Carrito> pendientes = carritoRepository.findByUsuarioEmailAndFechaCompraIsNull(usuarioEmail);
        LocalDate hoy = LocalDate.now();
        for (Carrito c : pendientes) {
            c.setFechaCompra(hoy);
            carritoRepository.save(c);
        }
        long ordenId = System.currentTimeMillis() / 1000L;
        return java.util.Map.of("status", "OK", "ordenId", ordenId);
    }

    private String safeGetString(Object obj, String[] methodNames) {
        if (obj == null) return "";
        for (String mName : methodNames) {
            try {
                Method m = obj.getClass().getMethod(mName);
                Object val = m.invoke(obj);
                if (val != null) return String.valueOf(val);
            } catch (NoSuchMethodException ignored) {
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    private int safeGetInt(Object obj, String[] methodNames) {
        if (obj == null) return 0;
        for (String mName : methodNames) {
            try {
                Method m = obj.getClass().getMethod(mName);
                Object val = m.invoke(obj);
                if (val instanceof Number) return ((Number) val).intValue();
                if (val instanceof String) {
                    try {
                        return Integer.parseInt(((String) val).replaceAll("\\D", ""));
                    } catch (NumberFormatException ignored) {}
                }
            } catch (NoSuchMethodException ignored) {
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    @Transactional
public CarritoResponse eliminarItem(Long carritoId, String usuarioEmail) {
    if (carritoRepository.existsById(carritoId)) {
        carritoRepository.deleteById(carritoId);
    }
    return obtenerCarrito(usuarioEmail);
}

@Transactional
public CarritoResponse decrementarItem(Long carritoId, String usuarioEmail) {
    var opt = carritoRepository.findById(carritoId);
    if (opt.isPresent()) {
        Carrito c = opt.get();
        Integer cant = c.getCantidad() != null ? c.getCantidad() : 1;
        if (cant > 1) {
            c.setCantidad(cant - 1);
            carritoRepository.save(c);
        } else {
            carritoRepository.deleteById(carritoId);
        }
    }
    return obtenerCarrito(usuarioEmail);
}
}