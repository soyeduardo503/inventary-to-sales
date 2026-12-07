package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.LoteIngreso;
import com.epsilon.inventario.ventas.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoteIngresoRepository extends JpaRepository<LoteIngreso, Long> {
    // Buscar lotes con stock disponible, ordenados por fecha ascendente (PEPS)

    @Query("SELECT l FROM LoteIngreso l WHERE l.producto.id = :productoId AND l.cantidadRemanente > :cantidad ORDER BY l.fechaCompra ASC")
    List<LoteIngreso> buscarLotesDisponiblesPEPS(
            @Param("productoId") Long productoId,
            @Param("cantidad") Integer cantidad
    );

    @Query("SELECT l FROM LoteIngreso l WHERE l.producto.id = ?1 AND l.cantidadRemanente > ?2 ORDER BY l.fechaCompra ASC")
    public List<LoteIngreso> findByProductoIdAndCantidadRemanenteGreaterThanOrderByFechaCompraAsc(Long productoId, int i);
}
