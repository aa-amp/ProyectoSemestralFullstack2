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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.proyectosemestral.backend.model.RefreshToken;
import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.repositorio.UsuariosRepositorio;
import com.proyectosemestral.backend.service.RefreshTokenService;
import com.proyectosemestral.backend.util.JwtUtil;
import com.proyectosemestral.backend.dto.LoginDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación (JWT/OAuth2)", description = "Manejo de tokens de acceso y refresco")
public class AuthController {

    private final RefreshTokenService refreshTokenService;
    private final UsuariosRepositorio usuariosRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-minutes:15}")
    private int accessExpMinutes;

    @Value("${app.jwt.refresh-expiration-days:7}")
    private int refreshExpDays;

    public AuthController(
        RefreshTokenService refreshTokenService,
        UsuariosRepositorio usuariosRepositorio,
        PasswordEncoder passwordEncoder
    ) {
        this.refreshTokenService = refreshTokenService;
        this.usuariosRepositorio = usuariosRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Refrescar token de acceso", description = "Utiliza el token de refresco (en cookie) para obtener un nuevo Access Token y un nuevo Refresh Token.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Access Token refrescado exitosamente"),
        @ApiResponse(responseCode = "401", description = "Token de refresco inválido o ausente")
    })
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

    @Operation(summary = "Cerrar sesión", description = "Revoca el token de refresco y elimina la cookie.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sesión cerrada exitosamente")
    })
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

    @Operation(summary = "Obtener información del usuario autenticado", description = "Requiere autenticación JWT. Devuelve los atributos del usuario OAuth2.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Información de usuario obtenida"),
        @ApiResponse(responseCode = "401", description = "No autorizado o token JWT inválido")
    })
    @SecurityRequirement(name = "BearerAuth")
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

    @Operation(summary = "Inicio de sesión con credenciales (usuario/clave)", description = "Genera un Access Token JWT y establece un Refresh Token en una cookie si las credenciales son válidas.")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Login exitoso. Devuelve el Access Token.",
            content = @Content(mediaType = "application/json",
            schema = @Schema(example = "{\"accessToken\": \"eyJhbGciOiJIUzI1NiIsInR5c...\"}"))
        ),
        @ApiResponse(responseCode = "401", description = "No autorizado: Correo o clave incorrectos", content = @Content(schema = @Schema(example = "Clave incorrecta")))
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto, HttpServletResponse response) {
        Optional<Usuarios> maybe = usuariosRepositorio.findByCorreo(dto.getCorreo());
        if (maybe.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
        }

        Usuarios user = maybe.get();
        String almacenada = user.getClave();
        boolean coincide = false;

        if (almacenada != null) {
            if (passwordEncoder.matches(dto.getClave(), almacenada)) {
                coincide = true;
            } else {
                try {
                    java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
                    byte[] digest = md.digest(dto.getClave().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    String sha1 = java.util.HexFormat.of().formatHex(digest);
                    if (sha1.equalsIgnoreCase(almacenada)) {
                        coincide = true;
                        user.setClave(passwordEncoder.encode(dto.getClave()));
                        usuariosRepositorio.save(user);
                    }
                } catch (Exception e) {
                }
            }
        }

        if (!coincide) {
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