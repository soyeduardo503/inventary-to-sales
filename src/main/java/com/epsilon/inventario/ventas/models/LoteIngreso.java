package com.epsilon.inventario.ventas.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "lotes_ingreso")
@Data
public class LoteIngreso {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "producto_id", nullable = false)
  private Producto producto;

  @Column(name = "cantidad_comprada", nullable = false)
  private Integer cantidadComprada;

  @Column(name = "cantidad_remanente", nullable = false)
  private Integer cantidadRemanente; // De aquí el PEPS irá descontando

  @Column(name = "costo_unitario", nullable = false, precision = 10, scale = 2)
  private BigDecimal costoUnitario;

  @Column(name = "fecha_compra", updatable = false)
  private LocalDateTime fechaCompra;

  @PrePersist
  protected void onCreate() {
    this.fechaCompra = LocalDateTime.now();
    // Al crear el lote, el remanente es igual a la cantidad comprada originalmente
    if (this.cantidadRemanente == null) {
      this.cantidadRemanente = this.cantidadComprada;
    }
  }
}