package cl.transportesrapido.flota.mantenciones.dto;

import cl.transportesrapido.flota.mantenciones.model.EstadoMantencion;
import cl.transportesrapido.flota.mantenciones.model.Mantencion;
import cl.transportesrapido.flota.mantenciones.model.TipoMantencion;
import java.time.LocalDate;

public record MantencionResponse(
        Long id,
        String codigo,
        String patente,
        TipoMantencion tipo,
        String detalle,
        LocalDate fecha,
        EstadoMantencion estado) {

    public static MantencionResponse de(Mantencion m) {
        return new MantencionResponse(
                m.getId(),
                "M-" + String.format("%03d", m.getId()),
                m.getPatente(),
                m.getTipo(),
                m.getDetalle(),
                m.getFecha(),
                m.getEstado());
    }
}
