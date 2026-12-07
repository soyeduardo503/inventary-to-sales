package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.PromocionCalendario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PromocionCalendarioRepository extends JpaRepository<PromocionCalendario, Long> {

    @Query("SELECT p FROM PromocionCalendario p WHERE p.producto.id = :productoId " +
            "AND :fecha BETWEEN p.fechaInicio AND p.fechaFin AND p.activo = true")
    Optional<PromocionCalendario> buscarPromocionActiva(
            @Param("productoId") Long productoId,
            @Param("fecha") LocalDateTime fecha
    );
}
