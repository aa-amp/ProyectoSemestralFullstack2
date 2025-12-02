package com.proyectosemestral.backend.controller;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Pruebas", description = "Endpoint de verificación de disponibilidad")
public class TestController {

    @Operation(summary = "Endpoint de prueba", description = "Devuelve un mensaje simple para verificar que el backend esté activo.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mensaje de saludo devuelto exitosamente, el servidor está respondiendo correctamente")
    })

    @GetMapping
    public String hola() {
        return "Hola desde el backend";
    }
}