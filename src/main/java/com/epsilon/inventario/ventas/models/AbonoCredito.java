package com.epsilon.inventario.ventas.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "abonos_credito")
@Data
public class AbonoCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteCredito cliente;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId; // Operario que recibe el dinero

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_abono", updatable = false)
    private LocalDateTime fechaAbono;

    @PrePersist
    protected void onCreate() {
        this.fechaAbono = LocalDateTime.now();
    }
}