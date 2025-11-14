package com.proyectosemestral.backend.dto;

public class ProductDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private int precio;
    private String img;
    private String categoriaNombre;

    public ProductDTO(Long id, String nombre, String descripcion, int precio, String img, String categoriaNombre) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.img = img;
        this.categoriaNombre = categoriaNombre;
    }

    // getters y setters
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
    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
}