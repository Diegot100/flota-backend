package cl.transportesrapido.flota.vehiculos.dto;

import cl.transportesrapido.flota.vehiculos.model.EstadoVehiculo;
import cl.transportesrapido.flota.vehiculos.model.Vehiculo;

public record VehiculoResponse(
        String patente,
        String marca,
        String modelo,
        int anio,
        String tipo,
        int capacidad,
        int km,
        int kmUltMant,
        EstadoVehiculo estado,
        boolean requiereMantencion) {

    public static VehiculoResponse de(Vehiculo v) {
        return new VehiculoResponse(
                v.getPatente(), v.getMarca(), v.getModelo(), v.getAnio(), v.getTipo(),
                v.getCapacidad(), v.getKm(), v.getKmUltMant(), v.getEstado(), v.requiereMantencion());
    }
}
