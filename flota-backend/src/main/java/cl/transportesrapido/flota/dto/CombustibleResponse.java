package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.CargaCombustible;
import java.time.LocalDate;

public record CombustibleResponse(
        Long id,
        String codigo,
        String patente,
        Long conductorId,
        Long viajeId,
        double litros,
        int costo,
        LocalDate fecha) {

    public static CombustibleResponse de(CargaCombustible c) {
        return new CombustibleResponse(
                c.getId(),
                "F-" + String.format("%04d", c.getId()),
                c.getVehiculo().getPatente(),
                c.getConductor() == null ? null : c.getConductor().getId(),
                c.getViaje() == null ? null : c.getViaje().getId(),
                c.getLitros(),
                c.getCosto(),
                c.getFecha());
    }
}
