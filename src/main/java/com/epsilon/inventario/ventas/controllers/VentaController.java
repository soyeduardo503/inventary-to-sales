package com.epsilon.inventario.ventas.controllers;

import com.epsilon.inventario.ventas.models.Venta;
import com.epsilon.inventario.ventas.services.VentaService;
import com.epsilon.inventario.ventas.dto.ItemVentaDTO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VentaController {

    private final VentaService ventaService;

    /**
     * Registra una nueva venta utilizando lógica PEPS y promociones dinámicas.
     * POST http://localhost:8080/api/ventas/crear
     */
    @PostMapping("/crear")
    public ResponseEntity<?> crearVenta(@RequestBody SolicitudVentaDTO solicitud) {
        try {
            Venta nuevaVenta = ventaService.registrarVenta(
                    solicitud.getUsuarioId(),
                    solicitud.getClienteId(),
                    solicitud.getTipoPago(),
                    solicitud.getItems()
            );
            return ResponseEntity.ok(nuevaVenta);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error interno en el servidor: " + e.getMessage());
        }
    }

    @Data
    public static class SolicitudVentaDTO {
        private Long usuarioId;
        private Long clienteId;
        private Venta.TipoPago tipoPago;
        private List<ItemVentaDTO> items;
    }
}