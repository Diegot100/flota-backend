package cl.transportesrapido.flota.viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ViajeRequest(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @NotBlank(message = "El origen es obligatorio") @Size(max = 100) String origen,
        @NotBlank(message = "El destino es obligatorio") @Size(max = 100) String destino,
        @NotBlank(message = "El código de servicio es obligatorio") String servicio,
        @NotBlank(message = "La descripción de la carga es obligatoria") @Size(max = 200) String carga,
        @NotNull(message = "Los km estimados son obligatorios")
        @Positive(message = "Los km estimados deben ser mayores que cero")
        Integer kmEstimado) {
}
