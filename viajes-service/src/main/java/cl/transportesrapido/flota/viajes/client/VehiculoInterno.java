package cl.transportesrapido.flota.viajes.client;

public record VehiculoInterno(String patente, int km, int kmUltMant, EstadoVehiculo estado, boolean requiereMantencion) {
}
