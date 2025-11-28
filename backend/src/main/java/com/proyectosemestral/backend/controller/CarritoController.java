package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import com.proyectosemestral.backend.service.CarritoService;
import com.proyectosemestral.backend.dto.AgregarAlCarritoRequest;
import com.proyectosemestral.backend.dto.CarritoResponse;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @PostMapping("/agregar")
    public CarritoResponse agregar(@RequestBody AgregarAlCarritoRequest req) {
        return carritoService.agregarAlCarrito(req);
    }

    @GetMapping
    public CarritoResponse obtener(@RequestParam String usuarioEmail) {
        return carritoService.obtenerCarrito(usuarioEmail);
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody java.util.Map<String,String> body) {
        String usuarioEmail = body.get("usuarioEmail");
        if (usuarioEmail == null) return ResponseEntity.badRequest().body(java.util.Map.of("error","usuarioEmail requerido"));
        return ResponseEntity.ok(carritoService.checkout(usuarioEmail));
    }

    @DeleteMapping("/{carritoId}")
    public CarritoResponse eliminarItem(@PathVariable Long carritoId, @RequestParam String usuarioEmail) {
        return carritoService.eliminarItem(carritoId, usuarioEmail);
    }

    @PostMapping("/decrementar")
    public CarritoResponse decrementarItem(@RequestBody java.util.Map<String,String> body) {
        Long carritoId = Long.valueOf(body.get("carritoId"));
        String usuarioEmail = body.get("usuarioEmail");
        return carritoService.decrementarItem(carritoId, usuarioEmail);
    }
}




/*package com.proyectosemestral.backend.controller;

import com.proyectosemestral.backend.model.Carrito;
import com.proyectosemestral.backend.repositorio.CarritoRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Gestión de ítems en el carrito de compras")
@SecurityRequirement(name = "BearerAuth")
public class CarritoController {

    private final CarritoRepository repo;

    public CarritoController(CarritoRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Listar todos los ítems del carrito", description = "Recupera la lista completa de ítems en el carrito (o el historial de compras).")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de ítems del carrito obtenida exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado. Se requiere Access Token válido")
    })

    @GetMapping
    public List<Carrito> listar() {
        return repo.findAll();
    }

    @Operation(summary = "Agregar un nuevo ítem al carrito", description = "Crea un nuevo registro de ítem en el carrito de compras.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ítem agregado al carrito"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida o campos faltantes"),
        @ApiResponse(responseCode = "401", description = "No autorizado")
    })

    @PostMapping
    public Carrito agregar(@RequestBody Carrito c) {
        return repo.save(c);
    }

    @Operation(summary = "Actualizar un ítem del carrito", description = "Permite modificar un ítem existente, por lo general para cambiar la cantidad.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ítem del carrito actualizado"),
        @ApiResponse(responseCode = "400", description = "Cuerpo de solicitud inválido"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "404", description = "Ítem de carrito no encontrado")
    })

    @PutMapping("/{id}")
    public Carrito actualizar(@PathVariable Long id, @RequestBody Carrito c) {
        c.setId(id);
        return repo.save(c);
    }

    @Operation(summary = "Eliminar un ítem del carrito", description = "Elimina un ítem específico del carrito por su ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ítem del carrito eliminado exitosamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "404", description = "Ítem no encontrado")
    })

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        repo.deleteById(id);
    }
}*/