package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    @Query("SELECT v FROM Venta v WHERE v.cliente.id = :clienteId AND v.tipoPago = 'CREDITO' AND v.fechaVenta BETWEEN :inicio AND :fin")
    List<Venta> buscarVentasCreditoPorClienteYFecha(
            @Param("clienteId") Long clienteId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );
}
