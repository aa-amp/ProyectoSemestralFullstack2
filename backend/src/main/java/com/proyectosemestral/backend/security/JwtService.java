package com.proyectosemestral.backend.security;

import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-minutes:15}")
    private int accessExpMinutes;

    public String generateToken(Usuarios usuario) {
        return JwtUtil.generateToken(
            usuario.getCorreo(),
            usuario.getRol(),
            jwtSecret,
            accessExpMinutes
        );
    }
}