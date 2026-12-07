package cl.transportesrapido.flota.conductores.dto;

import cl.transportesrapido.flota.conductores.model.EstadoConductor;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoConductorRequest(
        @NotNull(message = "El estado es obligatorio") EstadoConductor estado,
        boolean viajeCompletado) {
}
