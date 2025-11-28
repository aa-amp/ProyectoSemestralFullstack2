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
import java.util.Optional;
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
        Long productoId = req.getProductoId();
        String usuarioEmail = req.getUsuarioEmail();
        Integer cantidadReq = req.getCantidad();

        Producto producto = productoRepositorio.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        List<Carrito> pendientes = carritoRepository.findByUsuarioEmailAndFechaCompraIsNull(usuarioEmail);
        Carrito existente = pendientes.stream()
                .filter(c -> c.getProducto() != null && c.getProducto().getId().equals(productoId))
                .findFirst().orElse(null);

        if (existente != null) {
            int nuevaCant = existente.getCantidad() != null ? existente.getCantidad() : 0;
            nuevaCant += (cantidadReq != null ? cantidadReq : 1);
            existente.setCantidad(nuevaCant);
            carritoRepository.save(existente);
        } else {
            Carrito nuevo = new Carrito();
            nuevo.setProducto(producto);
            nuevo.setUsuarioEmail(usuarioEmail);
            nuevo.setCantidad(cantidadReq != null ? cantidadReq : 1);
            carritoRepository.save(nuevo);
        }

        return obtenerCarrito(usuarioEmail);
    }

    public CarritoResponse obtenerCarrito(String usuarioEmail) {
        List<Carrito> pendientes = carritoRepository.findByUsuarioEmailAndFechaCompraIsNullWithProducto(usuarioEmail);

        List<CarritoItemResponse> items = pendientes.stream().map(c -> {
            Producto prod = c.getProducto();
            CarritoItemResponse it = new CarritoItemResponse();

            it.setId(c.getId());
            it.setProductoId(prod != null ? prod.getId() : null);
            it.setNombre(prod != null ? safeGetString(prod, new String[]{"getNombre", "getTitle", "getName"}) : null);
            it.setDescripcion(prod != null ? safeGetString(prod, new String[]{"getDescripcion", "getDesc", "getDescription"}) : "");
            it.setImg(prod != null ? safeGetString(prod, new String[]{"getImg", "getImagen", "getImage", "getImagenUrl", "getUrlImagen", "getRutaImagen"}) : "");
            it.setPrecio(prod != null ? safeGetInt(prod, new String[]{"getPrecio", "getPrice"}) : 0);
            it.setCantidad(c.getCantidad() != null ? c.getCantidad() : 1);
            it.setSubtotal(it.getPrecio() * it.getCantidad());

            return it;
        }).collect(Collectors.toList());

        CarritoResponse resp = new CarritoResponse();
        resp.setItems(items);
        resp.setTotal(items.stream().mapToInt(i -> i.getSubtotal()).sum());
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
        Optional<Carrito> opt = carritoRepository.findById(carritoId);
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