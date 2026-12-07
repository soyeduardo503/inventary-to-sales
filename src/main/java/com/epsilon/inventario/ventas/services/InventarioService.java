package com.epsilon.inventario.ventas.services;

import com.epsilon.inventario.ventas.models.LoteIngreso;
import com.epsilon.inventario.ventas.models.Producto;
import com.epsilon.inventario.ventas.repositories.LoteIngresoRepository;
import com.epsilon.inventario.ventas.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor // Genera el constructor para inyectar los repositorios automáticamente
public class InventarioService {

    private final ProductoRepository productoRepository;
    private final LoteIngresoRepository loteIngresoRepository;

    /**
     * Procesa la rebaja de stock usando la estrategia PEPS (FIFO)
     * y calcula la ganancia total basada en los costos de los lotes consumidos.
     * * @param productoId ID del producto vendido
     * @param cantidadAVender Cantidad total que el cliente está llevando
     * @param precioVenta Cobro real que se le hizo al cliente (ej: 0.85 o 0.75)
     * @return BigDecimal Ganancia calculada de la venta total de esta línea
     */
    @Transactional
    public BigDecimal procesarEgresoPEPS(Long productoId, int cantidadAVender, BigDecimal precioVenta) {
        // 1. Validar que el producto exista
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("El producto con ID " + productoId + " no existe."));

        // 2. Validar que haya stock global suficiente
        if (producto.getStockActual() < cantidadAVender) {
            throw new IllegalStateException("Stock insuficiente para el producto: " + producto.getNombre()
                    + ". Stock disponible: " + producto.getStockActual() + ", Solicitado: " + cantidadAVender);
        }

        // 3. Traer los lotes con inventario disponible ordenados del más antiguo al más nuevo
        // Cambia la línea vieja por esta:
        List<LoteIngreso> lotesDisponibles = loteIngresoRepository
                .buscarLotesDisponiblesPEPS(productoId, 0);

        int cantidadPendientePorDescontar = cantidadAVender;
        BigDecimal costoTotalConsumido = BigDecimal.ZERO;

        // 4. Algoritmo PEPS: Iterar lote por lote hasta completar la venta
        for (LoteIngreso lote : lotesDisponibles) {
            if (cantidadPendientePorDescontar <= 0) break;

            int disponibleEnLote = lote.getCantidadRemanente();

            if (disponibleEnLote >= cantidadPendientePorDescontar) {
                // Caso A: El lote actual tiene suficiente para cubrir todo lo que falta
                lote.setCantidadRemanente(disponibleEnLote - cantidadPendientePorDescontar);

                // Acumular costo: cantidad * costo_unitario_lote
                BigDecimal costoLinea = BigDecimal.valueOf(cantidadPendientePorDescontar).multiply(lote.getCostoUnitario());
                costoTotalConsumido = costoTotalConsumido.add(costoLinea);

                cantidadPendientePorDescontar = 0;
            } else {
                // Caso B: El lote no da abasto solo, lo consumimos por completo y pasamos al siguiente
                lote.setCantidadRemanente(0);

                BigDecimal costoLinea = BigDecimal.valueOf(disponibleEnLote).multiply(lote.getCostoUnitario());
                costoTotalConsumido = costoTotalConsumido.add(costoLinea);

                cantidadPendientePorDescontar -= disponibleEnLote;
            }

            // Guardar los cambios del lote en la base de datos
            loteIngresoRepository.save(lote);
        }

        // 5. Actualizar el stock general de la tabla principal de productos
        producto.setStockActual(producto.getStockActual() - cantidadAVender);
        productoRepository.save(producto);

        // 6. Calcular ganancia: Ingreso total obtenido - Costo real de los lotes consumidos
        BigDecimal ingresoTotal = precioVenta.multiply(BigDecimal.valueOf(cantidadAVender));
        BigDecimal gananciaTotal = ingresoTotal.subtract(costoTotalConsumido);

        return gananciaTotal;
    }
}