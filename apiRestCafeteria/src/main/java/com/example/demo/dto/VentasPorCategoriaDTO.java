package com.example.demo.dto;

public class VentasPorCategoriaDTO {

    private String categoria;
    private Double total;

    public VentasPorCategoriaDTO(String categoria, Double total) {
        this.categoria = categoria;
        this.total = total;
    }

    public String getCategoria() {
        return categoria;
    }

    public Double getTotal() {
        return total;
    }
}
