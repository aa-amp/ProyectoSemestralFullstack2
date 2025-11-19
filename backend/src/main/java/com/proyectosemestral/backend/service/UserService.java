package com.proyectosemestral.backend.service;

import org.springframework.stereotype.Service;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import com.proyectosemestral.backend.model.Usuarios;

@Service
public class UserService {
    private final UsuariosRepositorio usuariosRepositorio;
    private final String adminEmail = "aa.ampuero@duocuc.cl";

    public UserService(UsuariosRepositorio usuariosRepositorio) {
        this.usuariosRepositorio = usuariosRepositorio;
    }

    public Usuarios createOrUpdateUserIfAbsent(String correo, String nombreCompleto) {
        return usuariosRepositorio.findByCorreo(correo).map(u -> {
            u.setNombreCompleto(nombreCompleto);
            return usuariosRepositorio.save(u);
        }).orElseGet(() -> {
            Usuarios u = new Usuarios();
            u.setCorreo(correo);
            u.setNombreCompleto(nombreCompleto);
            u.setRol(adminEmail.equalsIgnoreCase(correo) ? "ROLE_ADMIN" : "ROLE_USER");
            return usuariosRepositorio.save(u);
        });
    }
}