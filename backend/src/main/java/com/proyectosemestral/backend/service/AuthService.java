package com.proyectosemestral.backend.service;
import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import com.proyectosemestral.backend.security.JwtService;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuariosRepositorio usuariosRepositorio;
    private final JwtService jwtService;

    public AuthService(UsuariosRepositorio usuariosRepositorio, JwtService jwtService) {
        this.usuariosRepositorio = usuariosRepositorio;
        this.jwtService = jwtService;
    }

    public String login(String correo, String clave) {
        Usuarios usuario = usuariosRepositorio.findByCorreo(correo)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getClave() == null || !usuario.getClave().equals(clave)) {
            throw new RuntimeException("Clave incorrecta");
        }

        return jwtService.generateToken(usuario);
    }
}
