package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.AbonoCredito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbonoCreditoRepository extends JpaRepository<AbonoCredito, Long> {
}