package com.proyectosemestral.backend.controller;

import java.util.Optional;
import java.util.Map;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.proyectosemestral.backend.model.RefreshToken;
import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import com.proyectosemestral.backend.service.RefreshTokenService;
import com.proyectosemestral.backend.util.JwtUtil;
import com.proyectosemestral.backend.dto.LoginDTO;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;
    private final UsuariosRepositorio usuariosRepositorio;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-minutes:15}")
    private int accessExpMinutes;

    @Value("${app.jwt.refresh-expiration-days:7}")
    private int refreshExpDays;

    public AuthController(
        RefreshTokenService refreshTokenService,
        UsuariosRepositorio usuariosRepositorio
    ) {
        this.refreshTokenService = refreshTokenService;
        this.usuariosRepositorio = usuariosRepositorio;
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return ResponseEntity.status(401).body("No refresh token");

        String refresh = null;
        for (Cookie c : cookies) {
            if ("refreshToken".equals(c.getName())) {
                refresh = c.getValue();
            }
        }
        if (refresh == null) return ResponseEntity.status(401).body("No refresh token");

        Optional<RefreshToken> maybe = refreshTokenService.findValidByToken(refresh);
        if (maybe.isEmpty()) return ResponseEntity.status(401).body("Invalid refresh token");

        RefreshToken rt = maybe.get();
        refreshTokenService.revoke(rt);
        Usuarios user = rt.getUser();
        String newRefresh = refreshTokenService.createRefreshTokenForUser(user, refreshExpDays);

        Cookie cookie = new Cookie("refreshToken", newRefresh);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * refreshExpDays);
        cookie.setSecure(false); 
        response.addCookie(cookie);

        String accessToken = JwtUtil.generateToken(user.getCorreo(), user.getRol(), jwtSecret, accessExpMinutes);

        return ResponseEntity.ok(Map.of("accessToken", accessToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("refreshToken".equals(c.getName())) {
                    String token = c.getValue();
                    refreshTokenService.findValidByToken(token).ifPresent(rt -> refreshTokenService.revoke(rt));
                    Cookie del = new Cookie("refreshToken", null);
                    del.setPath("/");
                    del.setMaxAge(0);
                    response.addCookie(del);
                }
            }
        }
        return ResponseEntity.ok(Map.of("status", "logged_out"));
    }

    @GetMapping("/userinfo")
    public ResponseEntity<?> userInfo(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String correo = authentication.getName();
        Usuarios user = usuariosRepositorio.findByCorreo(correo).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no encontrado");
        }

        Map<String, Object> perfil = Map.of(
    "correo", user.getCorreo(),
    "nombreCompleto", user.getNombreCompleto(),
    "rut", user.getRut() != null ? user.getRut() : "",
    "rol", user.getRol()
);

        return ResponseEntity.ok(perfil);
    }

    
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginDTO dto, HttpServletResponse response) {
    Optional<Usuarios> maybe = usuariosRepositorio.findByCorreo(dto.getCorreo());
    if (maybe.isEmpty()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
    }

    Usuarios user = maybe.get();
    if (user.getClave() == null || !user.getClave().equals(dto.getClave())) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Clave incorrecta");
    }

    String accessToken = JwtUtil.generateToken(user.getCorreo(), user.getRol(), jwtSecret, accessExpMinutes);
    String refreshToken = refreshTokenService.createRefreshTokenForUser(user, refreshExpDays);

    Cookie cookie = new Cookie("refreshToken", refreshToken);
    cookie.setHttpOnly(true);
    cookie.setPath("/");
    cookie.setMaxAge(60 * 60 * 24 * refreshExpDays);
    cookie.setSecure(false); 
    response.addCookie(cookie);

    return ResponseEntity.ok(Map.of("accessToken", accessToken));
}
}