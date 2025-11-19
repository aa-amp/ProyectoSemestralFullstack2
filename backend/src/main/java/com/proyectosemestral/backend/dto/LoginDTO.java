package com.proyectosemestral.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para login tradicional con correo y clave")
public class LoginDTO {

    @Schema(description = "Correo electrónico del usuario", example = "usuario@duocuc.cl")
    private String correo;

    @Schema(description = "Clave del usuario", example = "clave123")
    private String clave;

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}