package cl.transportesrapido.flota.reportes.client;

import java.time.LocalDate;

public record ViajeInterno(Long id, String estado, int kmEstimado, LocalDate fecha) {
}
