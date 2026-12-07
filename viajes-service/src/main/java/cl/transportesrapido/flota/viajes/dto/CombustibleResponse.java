package cl.transportesrapido.flota.viajes.dto;

import cl.transportesrapido.flota.viajes.model.CargaCombustible;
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
                c.getPatente(),
                c.getConductorId(),
                c.getViajeId(),
                c.getLitros(),
                c.getCosto(),
                c.getFecha());
    }
}
