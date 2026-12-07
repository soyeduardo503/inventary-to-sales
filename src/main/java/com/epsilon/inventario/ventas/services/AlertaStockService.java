package com.epsilon.inventario.ventas.services;

import com.epsilon.inventario.ventas.models.Producto;
import com.epsilon.inventario.ventas.repositories.DetalleVentaRepository;
import com.epsilon.inventario.ventas.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j // Para pintar alertas en la consola del servidor
public class AlertaStockService {

    private final ProductoRepository productoRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ParametroSistemaService parametroService;

    /**
     * Tarea programada que evalúa el inventario.
     * En producción usará el parámetro FRECUENCIA_ALERTA_MINUTOS.
     * Para este ejemplo, corre automáticamente cada hora (cron estándar).
     */
    @Scheduled(cron = "0 0 * * * *")
    public void evaluarPuntosDeReorden() {
        log.info("Iniciando análisis dinámico de puntos de reorden...");

        // 1. Cargar parámetros globales del sistema
        int diasHistorial = parametroService.obtenerParametroEntero("DIAS_HISTORIAL_VENTA", 3);
        int diasSeguridad = parametroService.obtenerParametroEntero("DIAS_STOCK_SEGURIDAD", 1);

        List<Producto> productos = productoRepository.findAll();
        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(diasHistorial);

        for (Producto prod : productos) {
            // 2. Calcular Venta Media Diaria (VMD)
            int totalVendidoEnPeriodo = detalleVentaRepository.obtenerCantidadVendidaDesde(prod.getId(), fechaLimite);
            double ventaMediaDiaria = (double) totalVendidoEnPeriodo / diasHistorial;

            // 3. Obtener Tiempo de Reposición (TR) del producto
            int tiempoReposicion = prod.getTiempoReposicionDias();

            // 4. Calcular Stock de Seguridad (SS)
            double stockSeguridad = ventaMediaDiaria * diasSeguridad;

            // 5. Calcular Punto de Reorden (PR)
            double puntoReorden = (ventaMediaDiaria * tiempoReposicion) + stockSeguridad;

            // 6. Verificar si el stock actual perforó el Punto de Reorden
            if (prod.getStockActual() <= puntoReorden) {
                log.warn("¡ALERTA DE REABASTECIMIENTO! El producto [{}] tiene un stock actual de {} unidades. " +
                                "El Punto de Reorden calculado es de {} unidades. Se sugiere comprar hoy para evitar " +
                                "desabastecimiento en los próximos {} días.",
                        prod.getNombre(), prod.getStockActual(), Math.ceil(puntoReorden), tiempoReposicion);

                // NOTA: Aquí es donde engancharemos el envío de correos, alertas websockets o webhooks de mensajería.
            }
        }
    }
}