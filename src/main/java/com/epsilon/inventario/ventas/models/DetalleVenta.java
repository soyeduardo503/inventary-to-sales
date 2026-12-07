package com.epsilon.inventario.ventas.models;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Data;

@Entity
@Table(name = "detalle_ventas")
@Data
public class DetalleVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_regular", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioRegular;

    @Column(name = "precio_promocion", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPromocion;

    @Column(name = "ganancia_calculada", nullable = false, precision = 10, scale = 2)
    private BigDecimal gananciaCalculada;
}