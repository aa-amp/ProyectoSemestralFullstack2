package com.proyectosemestral.backend.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.proyectosemestral.backend.dto.RegistroDTO;
import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class RegistroController {

    private final UsuariosRepositorio usuariosRepositorio;
    private final String adminEmail = "aa.ampuero@duocuc.cl";

    public RegistroController(UsuariosRepositorio usuariosRepositorio) {
        this.usuariosRepositorio = usuariosRepositorio;
    }

    @PostMapping(path = {"/registrar", "/register"})
    public ResponseEntity<?> register(@RequestBody RegistroDTO dto) {
        if (dto.getCorreo() == null || dto.getCorreo().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Correo requerido"));
        }
        if (dto.getClave() == null || dto.getClave().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Clave requerida"));
        }
        if (usuariosRepositorio.findByCorreo(dto.getCorreo()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Usuario ya existe"));
        }
        Usuarios u = new Usuarios();
        u.setCorreo(dto.getCorreo());
        u.setClave(dto.getClave());
        u.setNombreCompleto(dto.getNombreCompleto());
        u.setRut(dto.getRut());
        u.setRol(adminEmail.equalsIgnoreCase(dto.getCorreo()) ? "ROLE_ADMIN" : "ROLE_USER");
        try {
            Usuarios saved = usuariosRepositorio.save(u);
            return ResponseEntity.created(URI.create("/api/auth/users/" + saved.getId())).body(Map.of(
                "id", saved.getId(),
                "correo", saved.getCorreo(),
                "nombreCompleto", saved.getNombreCompleto(),
                "rol", saved.getRol()
            ));
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Usuario ya existe"));
        }
    }
}