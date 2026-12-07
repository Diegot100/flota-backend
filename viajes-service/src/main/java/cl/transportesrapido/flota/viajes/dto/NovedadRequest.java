package cl.transportesrapido.flota.viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NovedadRequest(
        @NotBlank(message = "El texto de la novedad es obligatorio")
        @Size(max = 500, message = "La novedad no puede superar 500 caracteres")
        String texto) {
}
