package com.epsilon.inventario.ventas.controllers;

import com.epsilon.inventario.ventas.models.ParametroSistema;
import com.epsilon.inventario.ventas.repositories.ParametroSistemaRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ParametroController {

    private final ParametroSistemaRepository parametroRepository;

    /**
     * Obtiene la lista completa de parámetros del sistema.
     * GET http://localhost:8080/api/parametros
     */
    @GetMapping
    public List<ParametroSistema> listarParametros() {
        return parametroRepository.findAll();
    }

    /**
     * Actualiza el valor de un parámetro específico por su clave.
     * PUT http://localhost:8080/api/parametros/actualizar
     */
    @PutMapping("/actualizar")
    public ResponseEntity<?> actualizarParametro(@RequestBody SolicitudParametroDTO solicitud) {
        try {
            ParametroSistema parametro = parametroRepository.findByClave(solicitud.getClave())
                    .orElseThrow(() -> new IllegalArgumentException("El parámetro especificado no existe."));

            parametro.setValor(solicitud.getValor());
            parametroRepository.save(parametro);

            return ResponseEntity.ok("Parámetro [" + solicitud.getClave() + "] actualizado correctamente a: " + solicitud.getValor());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al modificar el parámetro: " + e.getMessage());
        }
    }

    @Data
    public static class SolicitudParametroDTO {
        private String clave;
        private String valor;
    }
}