package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.ClienteCredito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteCreditoRepository extends JpaRepository<ClienteCredito, Long> {
}
