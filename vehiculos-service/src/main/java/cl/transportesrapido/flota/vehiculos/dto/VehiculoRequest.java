package cl.transportesrapido.flota.vehiculos.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record VehiculoRequest(
        @NotBlank(message = "La patente es obligatoria")
        @Pattern(regexp = "^[A-Za-z0-9]{5,8}$", message = "La patente debe tener entre 5 y 8 caracteres alfanuméricos")
        String patente,
        @NotBlank(message = "La marca es obligatoria") String marca,
        @NotBlank(message = "El modelo es obligatorio") String modelo,
        @NotNull(message = "El año es obligatorio")
        @Min(value = 1990, message = "El año mínimo es 1990")
        @Max(value = 2100, message = "El año máximo es 2100")
        Integer anio,
        @NotBlank(message = "El tipo es obligatorio") String tipo,
        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor que cero")
        Integer capacidad,
        @NotNull(message = "El kilometraje es obligatorio")
        @PositiveOrZero(message = "El kilometraje no puede ser negativo")
        Integer km,
        @PositiveOrZero(message = "El km de última mantención no puede ser negativo")
        Integer kmUltMant) {
}
