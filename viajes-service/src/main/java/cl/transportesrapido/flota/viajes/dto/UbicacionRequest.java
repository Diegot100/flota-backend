package cl.transportesrapido.flota.viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UbicacionRequest(
        @NotBlank(message = "El lugar es obligatorio") @Size(max = 150) String lugar,
        @Size(max = 10) String hora) {
}
