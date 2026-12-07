package com.epsilon.inventario.ventas.controllers;

import com.epsilon.inventario.ventas.models.AbonoCredito;
import com.epsilon.inventario.ventas.services.CobroService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cobros")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CobroController {

    private final CobroService cobroService;

    /**
     * Aplica un abono al saldo del cliente considerando la regla de descuento del mismo día.
     * POST http://localhost:8080/api/cobros/abonar
     */
    @PostMapping("/abonar")
    public ResponseEntity<?> registrarAbono(@RequestBody SolicitudAbonoDTO solicitud) {
        try {
            AbonoCredito nuevoAbono = cobroService.registrarAbono(
                    solicitud.getClienteId(),
                    solicitud.getUsuarioId(),
                    solicitud.getMonto()
            );
            return ResponseEntity.ok(nuevoAbono);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al procesar el abono: " + e.getMessage());
        }
    }

    @Data
    public static class SolicitudAbonoDTO {
        private Long clienteId;
        private Long usuarioId;
        private BigDecimal monto;
    }
}