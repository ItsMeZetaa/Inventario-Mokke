package com.inventario.esp32.models;

public class Producto {
    private String id;
    private String nombre;
    private String descripcion;
    private double peso;
    private int cantidad;
    private String categoria;
    private long timestamp;
    private String userId;

    // Constructor vacío necesario para Firebase
    public Producto() {
    }

    // Constructor completo
    public Producto(String id, String nombre, String descripcion, double peso,
                    int cantidad, String categoria, long timestamp, String userId) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.peso = peso;
        this.cantidad = cantidad;
        this.categoria = categoria;
        this.timestamp = timestamp;
        this.userId = userId;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPeso() {
        return peso;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getCategoria() {
        return categoria;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getUserId() {
        return userId;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}