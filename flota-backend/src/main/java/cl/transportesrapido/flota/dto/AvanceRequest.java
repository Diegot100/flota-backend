package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.EstadoViaje;
import jakarta.validation.constraints.NotNull;

public record AvanceRequest(
        @NotNull(message = "El estado destino es obligatorio") EstadoViaje estado) {
}
