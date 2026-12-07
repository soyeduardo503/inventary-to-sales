package com.epsilon.inventario.ventas.services;

import com.epsilon.inventario.ventas.repositories.ParametroSistemaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParametroSistemaService {

    private final ParametroSistemaRepository parametroRepository;

    /**
     * Obtiene el valor de un parámetro convertido a entero.
     * Si no existe, devuelve un valor por defecto seguro.
     */
    public int obtenerParametroEntero(String clave, int valorPorDefecto) {
        return parametroRepository.findByClave(clave)
                .map(param -> Integer.parseInt(param.getValor()))
                .orElse(valorPorDefecto);
    }
}