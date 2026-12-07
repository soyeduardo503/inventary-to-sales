package com.epsilon.inventario.ventas.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "productos")
@Data // Genera getters, setters, toString, equals y hashCode automáticamente con Lombok
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "codigo_barras", unique = true, length = 50)
    private String codigoBarras;

    @Column(name = "precio_venta_estandar", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVentaEstandar;

    @Column(name = "stock_actual")
    private Integer stockActual = 0;

    @Column(name = "tiempo_reposicion_dias")
    private Integer tiempoReposicionDias = 2;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}