package cl.transportesrapido.flota.vehiculos.dto;

import cl.transportesrapido.flota.vehiculos.model.EstadoVehiculo;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CambioEstadoVehiculoRequest(
        @NotNull(message = "El estado es obligatorio") EstadoVehiculo estado,
        @PositiveOrZero(message = "Los km recorridos no pueden ser negativos") Integer kmRecorridos) {
}
