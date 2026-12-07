package cl.transportesrapido.flota.viajes.dto;

import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import jakarta.validation.constraints.NotNull;

public record AvanceRequest(
        @NotNull(message = "El estado destino es obligatorio") EstadoViaje estado) {
}
