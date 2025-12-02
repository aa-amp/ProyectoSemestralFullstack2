package com.proyectosemestral.backend.controller;

import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import com.proyectosemestral.backend.dto.UsuarioDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios (CRUD)")
public class UsuarioController {

    private final UsuariosRepositorio repo;

    public UsuarioController(UsuariosRepositorio repo) {
        this.repo = repo;
    }

    private UsuarioDTO toDTO(Usuarios u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(u.getId());
        dto.setCorreo(u.getCorreo());
        dto.setNombreCompleto(u.getNombreCompleto());
        dto.setRut(u.getRut());
        dto.setRol(u.getRol());
        return dto;
    }

    @Operation(summary = "Listar usuarios", description = "Obtiene la lista completa de usuarios registrados.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar() {
        return ResponseEntity.ok(repo.findAll().stream().map(this::toDTO).collect(Collectors.toList()));
    }

    @Operation(summary = "Obtener usuario por ID", description = "Busca un usuario específico por su identificador.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(u -> ResponseEntity.ok(toDTO(u)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario en el sistema.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Usuario ya existe")
    })
    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@RequestBody Usuarios body) {
        if (body.getCorreo() == null || body.getCorreo().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if (repo.findByCorreo(body.getCorreo()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Usuarios saved = repo.save(body);
        return ResponseEntity.created(URI.create("/api/usuarios/" + saved.getId())).body(toDTO(saved));
    }

    @Operation(summary = "Actualizar usuario", description = "Actualiza los datos de un usuario existente.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long id, @RequestBody Usuarios body) {
        return repo.findById(id).map(u -> {
            if (body.getNombreCompleto() != null) u.setNombreCompleto(body.getNombreCompleto());
            if (body.getRut() != null) u.setRut(body.getRut());
            if (body.getRol() != null) u.setRol(body.getRol());
            Usuarios saved = repo.save(u);
            return ResponseEntity.ok(toDTO(saved));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @Operation(summary = "Eliminar usuario", description = "Elimina un usuario por su ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return repo.findById(id).map(u -> {
            repo.delete(u);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}