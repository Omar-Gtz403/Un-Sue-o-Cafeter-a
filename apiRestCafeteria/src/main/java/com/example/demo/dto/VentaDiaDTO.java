package com.example.demo.dto;

import java.util.Date;

public class VentaDiaDTO {

    private Date fecha;
    private Double total;

    public VentaDiaDTO(Date fecha, Double total) {
        this.fecha = fecha;
        this.total = total;
    }

    public Date getFecha() {
        return fecha;
    }

    public Double getTotal() {
        return total;
    }
}
