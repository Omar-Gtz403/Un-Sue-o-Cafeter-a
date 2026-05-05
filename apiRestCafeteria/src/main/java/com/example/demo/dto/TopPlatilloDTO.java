package com.example.demo.dto;

public class TopPlatilloDTO {
    private String nombre;
    private Long cantidad;

    public TopPlatilloDTO(String nombre, Long cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    public String getNombre() { return nombre; }
    public Long getCantidad() { return cantidad; }
}
