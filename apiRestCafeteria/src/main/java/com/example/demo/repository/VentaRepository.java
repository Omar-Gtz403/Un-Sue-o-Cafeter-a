package com.example.demo.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.dto.VentaDiaDTO;
import com.example.demo.dto.VentaMesDTO;
import com.example.demo.dto.VentasPorCategoriaDTO;
import com.example.demo.entity.Venta;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    Optional<Venta> findByFolio(String folio);

    Optional<Venta> findByPaypalOrderId(String paypalOrderId);

    List<Venta> findByStatusAndFechaBefore(Integer status, LocalDateTime fecha);

    // Ventas por día (solo estados 1-4)
    @Query(
        "SELECT new com.example.demo.dto.VentaDiaDTO(" +
        "   FUNCTION('DATE', v.fecha), " +
        "   SUM(v.total) " +
        ") " +
        "FROM Venta v " +
        "WHERE v.status IN (1,2,3,4) " +
        "GROUP BY FUNCTION('DATE', v.fecha) " +
        "ORDER BY FUNCTION('DATE', v.fecha)"
    )
    List<VentaDiaDTO> ventasPorDia();

    // Ventas por mes (solo estados 1-4)
    @Query(
        "SELECT new com.example.demo.dto.VentaMesDTO(" +
        "   FUNCTION('DATE_FORMAT', v.fecha, '%Y-%m'), " +
        "   SUM(v.total) " +
        ") " +
        "FROM Venta v " +
        "WHERE v.status IN (1,2,3,4) " +
        "GROUP BY FUNCTION('DATE_FORMAT', v.fecha, '%Y-%m') " +
        "ORDER BY FUNCTION('DATE_FORMAT', v.fecha, '%Y-%m')"
    )
    List<VentaMesDTO> ventasPorMes();

    // Ventas de hoy (solo estados 1-4)
    @Query(
        "SELECT COUNT(v), COALESCE(SUM(v.total),0) " +
        "FROM Venta v " +
        "WHERE v.status IN (1,2,3,4) " +
        "AND FUNCTION('DATE', v.fecha) = CURRENT_DATE"
    )
    Object ventasHoy();

    // Ventas del mes (solo estados 1-4)
    @Query(
        "SELECT COALESCE(SUM(v.total),0) " +
        "FROM Venta v " +
        "WHERE v.status IN (1,2,3,4) " +
        "AND FUNCTION('DATE_FORMAT', v.fecha, '%Y-%m') = " +
        "    FUNCTION('DATE_FORMAT', CURRENT_DATE, '%Y-%m')"
    )
    Double ventasMes();

    // Ventas por categoría (solo estados 1-4)
    @Query(
        "SELECT new com.example.demo.dto.VentasPorCategoriaDTO(" +
        "   c.nombre, " +
        "   SUM(d.cantidad * d.precioUnitario) " +
        ") " +
        "FROM Venta v " +
        "JOIN v.detalles d " +
        "JOIN d.producto p " +
        "JOIN p.categoria c " +
        "WHERE v.fecha BETWEEN :inicio AND :fin " +
        "  AND v.status IN (1,2,3,4) " +
        "GROUP BY c.nombre " +
        "ORDER BY SUM(d.cantidad * d.precioUnitario) DESC"
    )
    List<VentasPorCategoriaDTO> ventasPorCategoria(
        @Param("inicio") LocalDateTime inicio,
        @Param("fin") LocalDateTime fin
    );

}
