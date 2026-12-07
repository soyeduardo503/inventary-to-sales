package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Suma todas las cantidades vendidas de un producto desde una fecha específica hasta hoy
    @Query("SELECT COALESCE(SUM(dv.cantidad), 0) FROM DetalleVenta dv " +
            "JOIN dv.venta v " +
            "WHERE dv.producto.id = :productoId AND v.fechaVenta >= :fechaLimite")
    int obtenerCantidadVendidaDesde(
            @Param("productoId") Long productoId,
            @Param("fechaLimite") LocalDateTime fechaLimite
    );
    List<DetalleVenta> findByVentaId(Long ventaId);
}
