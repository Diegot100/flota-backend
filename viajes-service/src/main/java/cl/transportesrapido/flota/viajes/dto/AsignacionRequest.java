package cl.transportesrapido.flota.viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AsignacionRequest(
        @NotBlank(message = "La patente es obligatoria") String patente,
        @NotNull(message = "El conductor es obligatorio") Long conductorId) {
}
