package cl.transportesrapido.flota.facturacion.dto;

import cl.transportesrapido.flota.facturacion.model.EstadoFactura;
import cl.transportesrapido.flota.facturacion.model.Factura;
import cl.transportesrapido.flota.facturacion.model.FormaPago;
import java.time.LocalDate;

public record FacturaResponse(
        Long id,
        String codigo,
        Long viajeId,
        String viajeCodigo,
        Long clienteId,
        String clienteNombre,
        String servicio,
        String servicioNombre,
        String descripcion,
        int montoBase,
        int descuentoPct,
        int neto,
        int iva,
        int total,
        FormaPago formaPago,
        String observacion,
        EstadoFactura estado,
        LocalDate fechaCreacion,
        LocalDate fechaEmision,
        String motivoAnulacion,
        LocalDate fechaAnulacion) {

    public static FacturaResponse de(Factura f) {
        return new FacturaResponse(
                f.getId(),
                "FA-" + String.format("%04d", f.getId()),
                f.getViajeId(),
                "V-" + String.format("%04d", f.getViajeId()),
                f.getClienteId(),
                f.getClienteNombre(),
                f.getServicioCodigo(),
                f.getServicioNombre(),
                f.getDescripcion(),
                f.getMontoBase(),
                f.getDescuentoPct(),
                f.getNeto(),
                f.getIva(),
                f.getTotal(),
                f.getFormaPago(),
                f.getObservacion(),
                f.getEstado(),
                f.getFechaCreacion(),
                f.getFechaEmision(),
                f.getMotivoAnulacion(),
                f.getFechaAnulacion());
    }
}
