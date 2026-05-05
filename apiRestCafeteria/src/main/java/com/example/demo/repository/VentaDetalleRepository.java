package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.dto.TopPlatilloDTO;
import com.example.demo.entity.VentaDetalle;

public interface VentaDetalleRepository extends JpaRepository<VentaDetalle, Long> {

    @Query("SELECT new com.example.demo.dto.TopPlatilloDTO(" +
           "   COALESCE(p.nombreProducto, d.codigoBarras), " +
           "   SUM(d.cantidad) " +
           ") " +
           "FROM VentaDetalle d " +
           "LEFT JOIN d.producto p " +
           "JOIN d.venta v " +
           "WHERE v.fecha BETWEEN :inicio AND :fin " +
           "  AND v.status IN (1,2,3,4) " +
           "GROUP BY COALESCE(p.nombreProducto, d.codigoBarras) " +
           "ORDER BY SUM(d.cantidad) DESC")
    List<TopPlatilloDTO> obtenerTopPlatillos(@Param("inicio") LocalDateTime inicio, 
                                             @Param("fin") LocalDateTime fin);
}
