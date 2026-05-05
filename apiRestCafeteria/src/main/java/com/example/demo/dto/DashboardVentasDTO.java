package com.example.demo.dto;

import java.util.List;

public class DashboardVentasDTO {
	private KpisDTO kpis;
    private List<VentaDiaDTO> diarias;
    private List<VentaMesDTO> mensuales;
	public KpisDTO getKpis() {
		return kpis;
	}
	public void setKpis(KpisDTO kpis) {
		this.kpis = kpis;
	}
	public List<VentaDiaDTO> getDiarias() {
		return diarias;
	}
	public void setDiarias(List<VentaDiaDTO> diarias) {
		this.diarias = diarias;
	}
	public List<VentaMesDTO> getMensuales() {
		return mensuales;
	}
	public void setMensuales(List<VentaMesDTO> mensuales) {
		this.mensuales = mensuales;
	}
    
}
