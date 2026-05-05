package com.example.demo.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.example.demo.dto.*;
import com.example.demo.entity.Producto;
import com.example.demo.entity.Venta;
import com.example.demo.entity.VentaDetalle;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.VentaDetalleRepository;
import com.example.demo.repository.VentaRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
public class VentaService {

	private final VentaRepository ventaRepository;
	private final ProductoRepository productoRepository;
	 private final VentaDetalleRepository ventaDetalleRepository;
	 
	 public VentaService(
		        VentaRepository ventaRepository,
		        ProductoRepository productoRepository,
		        VentaDetalleRepository ventaDetalleRepository
		) {
		    this.ventaRepository = ventaRepository;
		    this.productoRepository = productoRepository;
		    this.ventaDetalleRepository = ventaDetalleRepository;
		}


	@Transactional
	public Venta registrarVenta(Venta venta) {
		for (VentaDetalle detalle : venta.getDetalles()) {
			detalle.setVenta(venta);

			Producto producto = productoRepository.findById(detalle.getCodigoBarras())
					.orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detalle.getCodigoBarras()));

			if (producto.getCantidadExistente() < detalle.getCantidad()) {
				throw new RuntimeException("Stock insuficiente para " + producto.getNombreProducto());
			}

			producto.setCantidadExistente(producto.getCantidadExistente() - detalle.getCantidad());
			productoRepository.save(producto);
		}
		return ventaRepository.save(venta);
	}

	@Transactional
	public Venta marcarComoPagada(Long id) {
	    Venta venta = ventaRepository.findById(id)
	        .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));

	    venta.setStatus(1); // ✅ PAGADO
	    return ventaRepository.save(venta);
	}
	public List<VentasPorCategoriaDTO> obtenerVentasPorCategoria(
	        LocalDate inicio,
	        LocalDate fin
	) {
	    LocalDateTime inicioDateTime = inicio.atStartOfDay();
	    LocalDateTime finDateTime = fin.atTime(23, 59, 59);

	    return ventaRepository.ventasPorCategoria(inicioDateTime, finDateTime);
	}


	// ✅ Nuevo método para traer detalles como DTO
	public List<VentaDetalleDTO> obtenerDetalles(Long ventaId) {
		Venta venta = ventaRepository.findById(ventaId)
				.orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + ventaId));
		return venta.getDetalles().stream().map(VentaDetalleDTO::new).collect(Collectors.toList());
	}
	public byte[] generarExcelVentas(LocalDate inicio, LocalDate fin) throws Exception {
	    Workbook wb = new XSSFWorkbook();
	    Sheet sheet = wb.createSheet("Reporte Ventas");

	    Row header = sheet.createRow(0);
	    String[] cols = {
	        "Folio", "Fecha", "Producto", "Cantidad",
	        "Precio Unitario", "Subtotal"
	    };

	    for (int i = 0; i < cols.length; i++) {
	        header.createCell(i).setCellValue(cols[i]);
	    }

	    List<Venta> ventas = ventaRepository.findAll()
	        .stream()
	        .filter(v -> !v.getFecha().toLocalDate().isBefore(inicio)
	                  && !v.getFecha().toLocalDate().isAfter(fin))
	        .collect(Collectors.toList());

	    int rowIdx = 1;
	    double totalGeneral = 0;

	    for (Venta v : ventas) {
	        for (VentaDetalle d : v.getDetalles()) {
	            double subtotal = d.getCantidad() * d.getPrecioUnitario();
	            totalGeneral += subtotal;

	            Row row = sheet.createRow(rowIdx++);
	            row.createCell(0).setCellValue(v.getFolio());
	            row.createCell(1).setCellValue(v.getFecha().toString());
	            row.createCell(2).setCellValue(
	                d.getProducto() != null
	                    ? d.getProducto().getNombreProducto()
	                    : d.getCodigoBarras()
	            );
	            row.createCell(3).setCellValue(d.getCantidad());
	            row.createCell(4).setCellValue(d.getPrecioUnitario());
	            row.createCell(5).setCellValue(subtotal);
	        }
	    }

	    Row totalRow = sheet.createRow(rowIdx);
	    totalRow.createCell(4).setCellValue("TOTAL");
	    totalRow.createCell(5).setCellValue(totalGeneral);

	    ByteArrayOutputStream out = new ByteArrayOutputStream();
	    wb.write(out);
	    wb.close();

	    return out.toByteArray();
	}
	public byte[] generarPdfVentas(LocalDate inicio, LocalDate fin) throws Exception {

	    Document document = new Document(PageSize.A4);
	    ByteArrayOutputStream out = new ByteArrayOutputStream();
	    PdfWriter.getInstance(document, out);

	    document.open();

	    Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
	    Font header = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
	    Font body = FontFactory.getFont(FontFactory.HELVETICA, 10);

	    document.add(new Paragraph("Reporte de Ventas", titulo));
	    document.add(new Paragraph("Del " + inicio + " al " + fin));
	    document.add(Chunk.NEWLINE);

	    PdfPTable table = new PdfPTable(6);
	    table.setWidthPercentage(100);

	    String[] cols = {
	        "Folio", "Fecha", "Producto",
	        "Cantidad", "Precio", "Subtotal"
	    };

	    for (String col : cols) {
	        PdfPCell cell = new PdfPCell(new Phrase(col, header));
	        cell.setBackgroundColor(Color.LIGHT_GRAY);
	        table.addCell(cell);
	    }

	    List<Venta> ventas = ventaRepository.findAll()
	        .stream()
	        .filter(v -> !v.getFecha().toLocalDate().isBefore(inicio)
	                  && !v.getFecha().toLocalDate().isAfter(fin))
	        .collect(Collectors.toList());

	    double total = 0;

	    for (Venta v : ventas) {
	        for (VentaDetalle d : v.getDetalles()) {
	            double subtotal = d.getCantidad() * d.getPrecioUnitario();
	            total += subtotal;

	            table.addCell(new Phrase(v.getFolio(), body));
	            table.addCell(new Phrase(v.getFecha().toString(), body));
	            table.addCell(new Phrase(
	                d.getProducto() != null
	                    ? d.getProducto().getNombreProducto()
	                    : d.getCodigoBarras(),
	                body
	            ));
	            table.addCell(new Phrase(String.valueOf(d.getCantidad()), body));
	            table.addCell(new Phrase(String.valueOf(d.getPrecioUnitario()), body));
	            table.addCell(new Phrase(String.valueOf(subtotal), body));
	        }
	    }

	    document.add(table);
	    document.add(Chunk.NEWLINE);
	    document.add(new Paragraph("TOTAL: $" + total, header));

	    document.close();
	    return out.toByteArray();
	}
	public List<TopPlatilloDTO> topPlatillos(String periodo) {
	    LocalDateTime ahora = LocalDateTime.now();
	    LocalDateTime inicio;

	    if (periodo == null) periodo = "mensual";

	    switch (periodo.toLowerCase()) {
	        case "diario":
	            inicio = ahora.toLocalDate().atStartOfDay();
	            break;
	        case "mensual":
	            inicio = ahora.withDayOfMonth(1).toLocalDate().atStartOfDay();
	            break;
	        case "anual":
	            inicio = ahora.withDayOfYear(1).toLocalDate().atStartOfDay();
	            break;
	        default:
	            throw new IllegalArgumentException("Periodo inválido");
	    }

	    return ventaDetalleRepository.obtenerTopPlatillos(inicio, ahora);
	}


	public Venta obtenerVentaPorFolio(String folio) {
	    return ventaRepository.findByFolio(folio)
	            .orElseThrow(() -> new RuntimeException("Venta no encontrada con folio: " + folio));
	}
	public List<Venta> listarVentas() {
		return ventaRepository.findAll();
	}
	@Transactional
	public Venta guardar(Venta venta) {
	    return ventaRepository.save(venta);
	}

	public List<VentaDTO> listarVentasDTO() {
		return ventaRepository.findAll().stream().map(VentaDTO::new).collect(Collectors.toList());
	}
	public Venta obtenerVentaPorId(Long id) {
	    return ventaRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
	}

	@Transactional
	public Venta actualizarStatus(Long id, Integer nuevoStatus) {
	    Venta venta = ventaRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
	    venta.setStatus(nuevoStatus);
	    return ventaRepository.save(venta);
	}
	public Venta obtenerPorOrderId(String orderId) {
	    return ventaRepository.findByPaypalOrderId(orderId)
	        .orElseThrow(() -> new RuntimeException(
	            "Venta no encontrada con orderId: " + orderId
	        ));
	}

	@Transactional
	public void marcarPagadaSiNoEsta(Venta venta) {
	    if (venta.getStatus() == null || venta.getStatus() != 1) {
	        venta.setStatus(1); // PAGADO
	        ventaRepository.save(venta);
	    }
	}
	public DashboardVentasDTO obtenerDashboard() {

	    DashboardVentasDTO dto = new DashboardVentasDTO();
	    KpisDTO kpis = new KpisDTO();

	    Object[] hoy = (Object[]) ventaRepository.ventasHoy();
	    long pedidosHoy = (long) hoy[0];
	    double totalHoy = (double) hoy[1];

	    double ventasMes = ventaRepository.ventasMes();

	    kpis.setVentasHoy(totalHoy);
	    kpis.setPedidosHoy(pedidosHoy);
	    kpis.setVentasMes(ventasMes);
	    kpis.setTicketPromedio(
	        pedidosHoy > 0 ? totalHoy / pedidosHoy : 0
	    );

	    dto.setKpis(kpis);
	    dto.setDiarias(
	        ventaRepository.ventasPorDia()
	            .stream()
	            .skip(Math.max(0,
	                ventaRepository.ventasPorDia().size() - 5))
	            .toList()
	    );
	    dto.setMensuales(ventaRepository.ventasPorMes());

	    return dto;
	}


}
