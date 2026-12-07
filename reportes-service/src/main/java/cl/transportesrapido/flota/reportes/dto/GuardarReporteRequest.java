package cl.transportesrapido.flota.reportes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record GuardarReporteRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 120, message = "El título no puede superar 120 caracteres") String titulo,
        LocalDate desde,
        LocalDate hasta) {
}
