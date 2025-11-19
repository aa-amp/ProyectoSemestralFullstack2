package com.proyectosemestral.backend.dto;

public class ProductoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private int precio;
    private String img;
    private String categoriaId;

    public ProductoDTO(Long id, String nombre, String descripcion, int precio, String img, String categoriaId) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.img = img;
        this.categoriaId = categoriaId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }

    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }

    public String getCategoriaId() { return categoriaId; }
    public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }
}