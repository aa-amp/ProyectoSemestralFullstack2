package com.proyectosemestral.backend.dto;

public class AgregarAlCarritoRequest {
    private Long productoId;
    private Integer cantidad;
    private String usuarioEmail;

    public AgregarAlCarritoRequest() {}

    public AgregarAlCarritoRequest(Long productoId, Integer cantidad, String usuarioEmail) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.usuarioEmail = usuarioEmail;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }
}