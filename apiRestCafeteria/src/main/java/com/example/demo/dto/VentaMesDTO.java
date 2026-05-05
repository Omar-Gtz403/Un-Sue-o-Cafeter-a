package com.example.demo.dto;

public class VentaMesDTO {
	private String mes;
    private double total;

    public VentaMesDTO(String mes, double total) {
        this.mes = mes;
        this.total = total;
    }

	public String getMes() {
		return mes;
	}

	public void setMes(String mes) {
		this.mes = mes;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double total) {
		this.total = total;
	}
    
}
