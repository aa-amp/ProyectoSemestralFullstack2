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

    public Usuarios createOrUpdateUserIfAbsent(String email, String displayName, String provider) {
        return usuariosRepositorio.findByEmail(email).map(u -> {
            u.setDisplayName(displayName);
            return usuariosRepositorio.save(u);
        }).orElseGet(() -> {
            Usuarios u = new Usuarios();
            u.setEmail(email);
            u.setDisplayName(displayName);
            u.setProvider(provider);
            u.setRole(adminEmail.equalsIgnoreCase(email) ? "ROLE_ADMIN" : "ROLE_USER");
            return usuariosRepositorio.save(u);
        });
    }
}