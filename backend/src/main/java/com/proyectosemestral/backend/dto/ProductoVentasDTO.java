package com.proyectosemestral.backend.dto;

public class ProductoVentasDTO {
    private String nombre;
    private Long totalVendidos;

    public ProductoVentasDTO(String nombre, Long totalVendidos) {
        this.nombre = nombre;
        this.totalVendidos = totalVendidos;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getTotalVendidos() { return totalVendidos; }
    public void setTotalVendidos(Long totalVendidos) { this.totalVendidos = totalVendidos; }
}