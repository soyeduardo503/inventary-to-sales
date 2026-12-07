package com.epsilon.inventario.ventas.controllers;

import com.epsilon.inventario.ventas.models.LoteIngreso;
import com.epsilon.inventario.ventas.models.Producto;
import com.epsilon.inventario.ventas.repositories.LoteIngresoRepository;
import com.epsilon.inventario.ventas.repositories.ProductoRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/lotes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LoteController {

    private final LoteIngresoRepository loteRepository;
    private final ProductoRepository productoRepository;

    /**
     * Registra el ingreso de un nuevo lote de mercancía comprada y actualiza el stock general.
     * POST http://localhost:8080/api/lotes/ingresar
     */
    @PostMapping("/ingresar")
    @Transactional
    public ResponseEntity<?> ingresarLote(@RequestBody SolicitudLoteDTO solicitud) {
        try {
            Producto producto = productoRepository.findById(solicitud.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

            if (solicitud.getCantidadComprada() <= 0) {
                return ResponseEntity.badRequest().body("La cantidad comprada debe ser mayor a cero.");
            }

            // 1. Crear y guardar el nuevo lote para el cálculo PEPS
            LoteIngreso nuevoLote = new LoteIngreso();
            nuevoLote.setProducto(producto);
            nuevoLote.setCantidadComprada(solicitud.getCantidadComprada());
            nuevoLote.setCantidadRemanente(solicitud.getCantidadComprada());
            nuevoLote.setCostoUnitario(solicitud.getCostoUnitario());
            loteRepository.save(nuevoLote);

            // 2. Impactar de forma ascendente el stock general en el catálogo
            producto.setStockActual(producto.getStockActual() + solicitud.getCantidadComprada());
            productoRepository.save(producto);

            return ResponseEntity.ok("Lote registrado exitosamente. Nuevo stock global: " + producto.getStockActual());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al registrar el lote: " + e.getMessage());
        }
    }

    @Data
    public static class SolicitudLoteDTO {
        private Long productoId;
        private Integer cantidadComprada;
        private BigDecimal costoUnitario;
    }
}