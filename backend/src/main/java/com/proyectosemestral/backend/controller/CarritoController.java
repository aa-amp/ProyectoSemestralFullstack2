package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.proyectosemestral.backend.service.CarritoService;
import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.model.Producto;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @PostMapping("/agregar")
    public ResponseEntity<?> agregar(@RequestBody Map<String, Object> req) {
        String usuarioEmail = (String) req.get("usuarioEmail");
        Object pid = req.get("productoId");
        Object cant = req.get("cantidad");
        if (usuarioEmail == null || pid == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "usuarioEmail y productoId requeridos"));
        }
        Long productoId = Long.valueOf(String.valueOf(pid));
        Integer cantidad = cant == null ? 1 : Integer.valueOf(String.valueOf(cant));
        Producto producto = new Producto();
        producto.setId(productoId);
        carritoService.agregarItem(usuarioEmail, productoId, cantidad, producto);
        List<Carrito> items = carritoService.obtenerPorUsuario(usuarioEmail);
        List<Map<String,Object>> mapped = items.stream().map(this::mapCarrito).collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("items", mapped));
    }

    @GetMapping
    public ResponseEntity<?> obtener(@RequestParam String usuarioEmail) {
        if (usuarioEmail == null || usuarioEmail.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "usuarioEmail requerido"));
        }
        List<Carrito> items = carritoService.obtenerPorUsuario(usuarioEmail);
        List<Map<String,Object>> mapped = items.stream().map(this::mapCarrito).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("items", mapped));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody Map<String,String> body) {
        String usuarioEmail = body.get("usuarioEmail");
        if (usuarioEmail == null) return ResponseEntity.badRequest().body(Map.of("error","usuarioEmail requerido"));
        List<Carrito> items = carritoService.checkout(usuarioEmail);
        List<Map<String,Object>> mapped = items.stream().map(this::mapCarrito).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("items", mapped));
    }

    @DeleteMapping("/{carritoId}")
    public ResponseEntity<?> eliminarItem(@PathVariable Long carritoId, @RequestParam String usuarioEmail) {
        if (usuarioEmail == null) return ResponseEntity.badRequest().body(Map.of("error","usuarioEmail requerido"));
        List<Carrito> items = carritoService.eliminarItem(carritoId, usuarioEmail);
        List<Map<String,Object>> mapped = items.stream().map(this::mapCarrito).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("items", mapped));
    }

    @PostMapping("/decrementar")
    public ResponseEntity<?> decrementarItem(@RequestBody Map<String,String> body) {
        Long carritoId = Long.valueOf(body.get("carritoId"));
        String usuarioEmail = body.get("usuarioEmail");
        List<Carrito> items = carritoService.decrementarItem(carritoId, usuarioEmail);
        List<Map<String,Object>> mapped = items.stream().map(this::mapCarrito).collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("items", mapped));
    }

    private Map<String,Object> mapCarrito(Carrito c) {
        Producto p = c.getProducto();
        Long productoId = p != null ? p.getId() : null;
        String img = p != null ? p.getImg() : null;
        String nombre = p != null ? p.getNombre() : null;
        String descripcion = p != null ? p.getDescripcion() : null;
        Object precio = p != null ? p.getPrecio() : null;
        return Map.of(
            "productoId", productoId,
            "productoCarritoId", c.getId(),
            "id", productoId,
            "img", img == null ? "" : img,
            "nombre", nombre == null ? "" : nombre,
            "descripcion", descripcion == null ? "" : descripcion,
            "precio", precio == null ? 0 : precio,
            "cantidad", c.getCantidad() == null ? 1 : c.getCantidad()
        );
    }
}