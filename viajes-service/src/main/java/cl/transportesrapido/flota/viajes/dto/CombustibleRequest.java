package cl.transportesrapido.flota.viajes.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record CombustibleRequest(
        @NotNull(message = "El viaje es obligatorio") Long viajeId,
        @NotNull(message = "Los litros son obligatorios")
        @Positive(message = "Los litros deben ser mayores que cero")
        Double litros,
        @NotNull(message = "El costo es obligatorio")
        @Positive(message = "El costo debe ser mayor que cero")
        Integer costo,
        LocalDate fecha) {
}
