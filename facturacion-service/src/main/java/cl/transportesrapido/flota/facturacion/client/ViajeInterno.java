package cl.transportesrapido.flota.facturacion.client;

public record ViajeInterno(
        Long id,
        Long clienteId,
        String clienteNombre,
        String origen,
        String destino,
        String servicio,
        String servicioNombre,
        int costo,
        String estado) {
}
