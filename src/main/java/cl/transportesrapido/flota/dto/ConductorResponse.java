package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.Conductor;
import cl.transportesrapido.flota.model.EstadoConductor;

public record ConductorResponse(
        Long id,
        String nombre,
        String licencia,
        EstadoConductor estado,
        int viajesCompletados) {

    public static ConductorResponse de(Conductor c) {
        return new ConductorResponse(c.getId(), c.getNombre(), c.getLicencia(), c.getEstado(), c.getViajesCompletados());
    }
}
