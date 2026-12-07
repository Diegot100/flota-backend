package cl.transportesrapido.flota.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record TipoServicioRequest(
        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9]{3,10}$", message = "El código debe tener entre 3 y 10 caracteres alfanuméricos")
        String codigo,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no puede superar 60 caracteres")
        String nombre,
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 255, message = "La descripción no puede superar 255 caracteres")
        String descripcion,
        @NotNull(message = "La tarifa base es obligatoria")
        @Positive(message = "La tarifa base debe ser mayor que cero")
        Integer tarifaBase,
        @NotNull(message = "La tarifa por km es obligatoria")
        @PositiveOrZero(message = "La tarifa por km no puede ser negativa")
        Integer tarifaKm) {
}
