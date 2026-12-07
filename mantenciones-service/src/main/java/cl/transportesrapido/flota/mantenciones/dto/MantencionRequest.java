package cl.transportesrapido.flota.mantenciones.dto;

import cl.transportesrapido.flota.mantenciones.model.TipoMantencion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MantencionRequest(
        @NotBlank(message = "La patente es obligatoria") String patente,
        @NotNull(message = "El tipo de mantención es obligatorio") TipoMantencion tipo,
        @NotBlank(message = "El detalle es obligatorio")
        @Size(max = 300, message = "El detalle no puede superar 300 caracteres") String detalle,
        LocalDate fecha) {
}
