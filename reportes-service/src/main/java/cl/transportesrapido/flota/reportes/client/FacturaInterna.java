package cl.transportesrapido.flota.reportes.client;

import java.time.LocalDate;

public record FacturaInterna(
        Long id,
        Long clienteId,
        String clienteNombre,
        String servicio,
        String servicioNombre,
        int neto,
        int iva,
        int total,
        String estado,
        LocalDate fechaEmision) {
}
