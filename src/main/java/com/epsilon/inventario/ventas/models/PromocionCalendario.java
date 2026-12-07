package com.epsilon.inventario.ventas.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "promociones_calendario")
@Data
public class PromocionCalendario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "nombre_promocion", nullable = false, length = 100)
    private String nombrePromocion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "precio_promocion", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPromocion;

    @Column(nullable = false)
    private Boolean activo = true;
}