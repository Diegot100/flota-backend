package cl.transportesrapido.flota.conductores.dto;

import cl.transportesrapido.flota.conductores.model.EstadoConductor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConductorRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,
        @NotBlank(message = "La licencia es obligatoria")
        @Size(max = 10, message = "La licencia no puede superar 10 caracteres")
        String licencia,
        EstadoConductor estado) {
}
