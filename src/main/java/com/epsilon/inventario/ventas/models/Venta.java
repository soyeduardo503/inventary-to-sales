package com.epsilon.inventario.ventas.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "ventas")
@Data
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vinculado temporalmente de forma básica; luego se amarra con Spring Security
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClienteCredito cliente;

    @Column(name = "fecha_venta", updatable = false)
    private LocalDateTime fechaVenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pago", nullable = false)
    private TipoPago tipoPago;

    @Column(name = "total_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalVenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_credito", nullable = false)
    private EstadoCredito estadoCredito = EstadoCredito.NOT_APPLICABLE;

    @PrePersist
    protected void onCreate() {
        this.fechaVenta = LocalDateTime.now();
    }

    public enum TipoPago {
        EFECTIVO, CREDITO
    }

    public enum EstadoCredito {
        PAGADO, PENDIENTE, NOT_APPLICABLE
    }
}