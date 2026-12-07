package cl.transportesrapido.flota.facturacion.dto;

import cl.transportesrapido.flota.facturacion.model.NotaCredito;
import java.time.LocalDate;

public record NotaCreditoResponse(
        Long id,
        String codigo,
        Long facturaId,
        String facturaCodigo,
        int monto,
        String motivo,
        LocalDate fecha) {

    public static NotaCreditoResponse de(NotaCredito n) {
        return new NotaCreditoResponse(
                n.getId(),
                "NC-" + String.format("%04d", n.getId()),
                n.getFacturaId(),
                "FA-" + String.format("%04d", n.getFacturaId()),
                n.getMonto(),
                n.getMotivo(),
                n.getFecha());
    }
}
