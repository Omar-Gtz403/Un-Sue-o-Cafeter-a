package com.example.demo.dto;

public class KpisDTO {
	private double ventasHoy;
    private long pedidosHoy;
    private double ventasMes;
    private double ticketPromedio;
	public double getVentasHoy() {
		return ventasHoy;
	}
	public void setVentasHoy(double ventasHoy) {
		this.ventasHoy = ventasHoy;
	}
	public long getPedidosHoy() {
		return pedidosHoy;
	}
	public void setPedidosHoy(long pedidosHoy) {
		this.pedidosHoy = pedidosHoy;
	}
	public double getVentasMes() {
		return ventasMes;
	}
	public void setVentasMes(double ventasMes) {
		this.ventasMes = ventasMes;
	}
	public double getTicketPromedio() {
		return ticketPromedio;
	}
	public void setTicketPromedio(double ticketPromedio) {
		this.ticketPromedio = ticketPromedio;
	}
    
}
