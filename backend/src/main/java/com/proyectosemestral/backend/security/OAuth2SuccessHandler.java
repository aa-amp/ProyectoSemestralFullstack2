package com.proyectosemestral.backend.security;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.proyectosemestral.backend.model.Usuarios;
import com.proyectosemestral.backend.service.RefreshTokenService;
import com.proyectosemestral.backend.service.UserService;
import com.proyectosemestral.backend.util.JwtUtil;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2SuccessHandler.class);

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-minutes:15}")
    private int accessExpMinutes;

    @Value("${app.jwt.refresh-expiration-days:7}")
    private int refreshExpDays;

    @Value("${app.frontend.redirect-url:http://localhost:3000/oauth2/callback}")
    private String frontendRedirectUrl;

    public OAuth2SuccessHandler(UserService userService, RefreshTokenService refreshTokenService) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof OAuth2User)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "OAuth2User expected");
            return;
        }

        OAuth2User oauthUser = (OAuth2User) principal;
        Map<String, Object> attrs = oauthUser.getAttributes();

        String email = (String) attrs.get("email");
        String name = (String) attrs.getOrDefault("name", attrs.getOrDefault("given_name", email));
        if (email == null || email.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Email not provided by OAuth2 provider");
            return;
        }

        // crea o actualiza usuario; devuelve la entidad Usuarios
        Usuarios user = userService.createOrUpdateUserIfAbsent(email, name, "google");

        // Generar access token usando JwtUtil (manejo seguro de excepciones)
        String accessToken;
        try {
            accessToken = JwtUtil.generateToken(user.getEmail(), user.getRole(), jwtSecret, accessExpMinutes);
        } catch (Exception e) {
            log.error("Failed to generate access token", e);
            response.sendRedirect(frontendRedirectUrl + "?error=token_generation");
            return;
        }

        log.info("Generated accessToken length: {}", accessToken == null ? "null" : accessToken.length());

        // Generar refresh token y guardarlo
        String refreshToken;
        try {
            refreshToken = refreshTokenService.createRefreshTokenForUser(user, refreshExpDays);
        } catch (Exception e) {
            log.error("Failed to create refresh token", e);
            response.sendRedirect(frontendRedirectUrl + "?error=refresh_generation");
            return;
        }

        // Poner refresh token en cookie httpOnly
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * refreshExpDays);
        cookie.setSecure(false); // en producción true y usar HTTPS
        response.addCookie(cookie);

        // Construir y loguear redirect con token (token URL-encoded)
        String encodedToken = URLEncoder.encode(accessToken, StandardCharsets.UTF_8);
        String redirect = frontendRedirectUrl;
        String separator = redirect.contains("?") ? "&" : "?";
        String redirectWithToken = redirect + separator + "token=" + encodedToken;

        log.info("OAuth success redirect: {}", redirectWithToken);

        response.sendRedirect(redirectWithToken);
    }
}