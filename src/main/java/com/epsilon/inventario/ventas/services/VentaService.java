package com.epsilon.inventario.ventas.services;

import com.epsilon.inventario.ventas.dto.ItemVentaDTO;
import com.epsilon.inventario.ventas.models.*;
import com.epsilon.inventario.ventas.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ClienteCreditoRepository clienteCreditoRepository;
    private final ProductoRepository productoRepository;
    private final PromocionCalendarioRepository promocionRepository;
    private final InventarioService inventarioService;

    /**
     * Registra una venta completa en el sistema.
     * Aplica reglas de promoción automáticas y lógica PEPS.
     */
    @Transactional
    public Venta registrarVenta(Long usuarioId, Long clienteId, Venta.TipoPago tipoPago, List<ItemVentaDTO> items) {
        LocalDateTime ahora = LocalDateTime.now();

        // 1. Crear el encabezado de la venta
        Venta venta = new Venta();
        venta.setUsuarioId(usuarioId);
        venta.setTipoPago(tipoPago);
        venta.setTotalVenta(BigDecimal.ZERO);

        // Si es a crédito, validamos y asignamos al cliente
        ClienteCredito cliente = null;
        if (tipoPago == Venta.TipoPago.CREDITO) {
            if (clienteId == null) {
                throw new IllegalArgumentException("Debe seleccionar un cliente obligatorio para ventas al crédito.");
            }
            cliente = clienteCreditoRepository.findById(clienteId)
                    .orElseThrow(() -> new IllegalArgumentException("El cliente especificado no existe."));
            venta.setCliente(cliente);
            venta.setEstadoCredito(Venta.EstadoCredito.PENDIENTE);
        } else {
            venta.setEstadoCredito(Venta.EstadoCredito.NOT_APPLICABLE);
        }

        // Guardamos inicialmente el encabezado para obtener el ID de la venta
        venta = ventaRepository.save(venta);
        BigDecimal totalAcumuladoVenta = BigDecimal.ZERO;

        // 2. Procesar cada producto del carrito de compras
        for (ItemVentaDTO item : items) {
            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado ID: " + item.getProductoId()));

            // Obtener precio regular base
            BigDecimal precioRegular = producto.getPrecioVentaEstandar();

            // Buscar si el producto goza de un descuento programado para HOY
            BigDecimal precioPromocion = promocionRepository.buscarPromocionActiva(producto.getId(), ahora)
                    .map(PromocionCalendario::getPrecioPromocion)
                    .orElse(precioRegular); // Si no hay promo, el precio promo es igual al regular

            // Determinar qué precio se le cobra en el momento de la transacción
            // (Tu regla: El cobro inicial a crédito se carga a precio regular por seguridad)
            BigDecimal precioCobradoActual = (tipoPago == Venta.TipoPago.CREDITO) ? precioRegular : precioPromocion;

            // 3. Ejecutar algoritmo PEPS (Rebaja stock lote por lote y calcula ganancia real)
            BigDecimal gananciaLinea = inventarioService.procesarEgresoPEPS(
                    producto.getId(),
                    item.getCantidad(),
                    precioCobradoActual
            );

            // 4. Crear el registro del detalle de la venta
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioRegular(precioRegular);
            detalle.setPrecioPromocion(precioPromocion);
            detalle.setGananciaCalculada(gananciaLinea);

            detalleVentaRepository.save(detalle);

            // Sumar al total general de la factura
            BigDecimal costoTotalLinea = precioCobradoActual.multiply(BigDecimal.valueOf(item.getCantidad()));
            totalAcumuladoVenta = totalAcumuladoVenta.add(costoTotalLinea);
        }

        // 5. Actualizar el total de la venta
        venta.setTotalVenta(totalAcumuladoVenta);
        ventaRepository.save(venta);

        // 6. Si es crédito, impactar de inmediato el saldo histórico del deudor
        if (tipoPago == Venta.TipoPago.CREDITO && cliente != null) {
            cliente.setSaldoPendiente(cliente.getSaldoPendiente().add(totalAcumuladoVenta));
            clienteCreditoRepository.save(cliente);
        }

        return venta;
    }
}