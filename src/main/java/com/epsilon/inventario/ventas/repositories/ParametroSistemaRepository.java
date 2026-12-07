package com.epsilon.inventario.ventas.repositories;

import com.epsilon.inventario.ventas.models.ParametroSistema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParametroSistemaRepository extends JpaRepository<ParametroSistema, Long> {
    Optional<ParametroSistema> findByClave(String clave);
}
