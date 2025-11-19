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

    @Value("${app.frontend.redirect-url:http://localhost:5173/oauth2/callback}")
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

        String correo = (String) attrs.get("email");
        String nombreCompleto = (String) attrs.getOrDefault("name", attrs.getOrDefault("given_name", correo));
        if (correo == null || correo.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Email no recibido desde OAuth2");
            return;
        }

        Usuarios user = userService.createOrUpdateUserIfAbsent(correo, nombreCompleto);

        String accessToken;
        try {
            accessToken = JwtUtil.generateToken(user.getCorreo(), user.getRol(), jwtSecret, accessExpMinutes);
        } catch (Exception e) {
            log.error("Fallo la creacion del token", e);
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

        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * refreshExpDays);
        cookie.setSecure(false); 
        response.addCookie(cookie);

        String encodedToken = URLEncoder.encode(accessToken, StandardCharsets.UTF_8);
        String redirect = frontendRedirectUrl;
        String separator = redirect.contains("?") ? "&" : "?";
        String redirectWithToken = redirect + separator + "token=" + encodedToken;

        log.info("OAuth success redirect: {}", redirectWithToken);

        response.sendRedirect(redirectWithToken);
    }
}