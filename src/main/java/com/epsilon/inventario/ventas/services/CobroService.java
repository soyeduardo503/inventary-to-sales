package com.epsilon.inventario.ventas.services;

import com.epsilon.inventario.ventas.models.*;
import com.epsilon.inventario.ventas.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CobroService {

    private final ClienteCreditoRepository clienteRepository;
    private final AbonoCreditoRepository abonoRepository;
    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    /**
     * Registra un pago/abono de un cliente y aplica recálculos automáticos
     * si paga deudas adquiridas el mismo día que tenían promoción.
     */
    @Transactional
    public AbonoCredito registrarAbono(Long clienteId, Long usuarioId, BigDecimal montoAAbonar) {
        ClienteCredito cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));

        if (montoAAbonar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto a abonar debe ser mayor a cero.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        LocalDate hoy = ahora.toLocalDate();

        // 1. APLICAR TU REGLA DE ORO: Buscar si el cliente tiene ventas al crédito realizadas HOY
        // Para aplicar el descuento automático si correspondía a un día de promoción.
        List<Venta> ventasDeHoy = ventaRepository.buscarVentasCreditoPorClienteYFecha(clienteId, hoy.atStartOfDay(), ahora);

        BigDecimal descuentoTotalOtorgado = BigDecimal.ZERO;

        for (Venta venta : ventasDeHoy) {
            if (venta.getEstadoCredito() == Venta.EstadoCredito.PENDIENTE) {

                // Revisar el detalle de los productos de esa venta para ver si tenían precio de promoción
                List<DetalleVenta> detalles = detalleVentaRepository.findByVentaId(venta.getId());
                BigDecimal ajusteVenta = BigDecimal.ZERO;

                for (DetalleVenta detalle : detalles) {
                    // Si el precio regular es mayor al precio de promoción, significa que hoy había descuento
                    if (detalle.getPrecioRegular().compareTo(detalle.getPrecioPromocion()) > 0) {
                        // Calcular la diferencia: (0.85 - 0.75) * cantidad = $1.00 de descuento
                        BigDecimal diferenciaUnitario = detalle.getPrecioRegular().subtract(detalle.getPrecioPromocion());
                        BigDecimal descuentoArticulo = diferenciaUnitario.multiply(BigDecimal.valueOf(detalle.getCantidad()));

                        ajusteVenta = ajusteVenta.add(descuentoArticulo);
                    }
                }

                if (ajusteVenta.compareTo(BigDecimal.ZERO) > 0) {
                    // Aplicar el descuento a la venta original
                    venta.setTotalVenta(venta.getTotalVenta().subtract(ajusteVenta));

                    // Si el ajuste cubre por completo la venta, marcarla como PAGADA
                    if (venta.getTotalVenta().compareTo(BigDecimal.ZERO) <= 0) {
                        venta.setTotalVenta(BigDecimal.ZERO);
                        venta.setEstadoCredito(Venta.EstadoCredito.PAGADO);
                    }
                    ventaRepository.save(venta);

                    // Acumular para restarlo del saldo general del cliente
                    descuentoTotalOtorgado = descuentoTotalOtorgado.add(ajusteVenta);
                }
            }
        }

        // 2. Si se otorgaron descuentos por pagar el mismo día, se restan del saldo pendiente del cliente
        if (descuentoTotalOtorgado.compareTo(BigDecimal.ZERO) > 0) {
            cliente.setSaldoPendiente(cliente.getSaldoPendiente().subtract(descuentoTotalOtorgado));
        }

        // 3. Procesar el abono real en efectivo que trae el cliente
        cliente.setSaldoPendiente(cliente.getSaldoPendiente().subtract(montoAAbonar));

        // Evitar saldos negativos por errores de redondeo o sobrepago
        if (cliente.getSaldoPendiente().compareTo(BigDecimal.ZERO) < 0) {
            cliente.setSaldoPendiente(BigDecimal.ZERO);
        }
        clienteRepository.save(cliente);

        // 4. Guardar el comprobante del abono en el historial
        AbonoCredito abono = new AbonoCredito();
        abono.setCliente(cliente);
        abono.setUsuarioId(usuarioId);
        abono.setMonto(montoAAbonar);

        return abonoRepository.save(abono);
    }
}