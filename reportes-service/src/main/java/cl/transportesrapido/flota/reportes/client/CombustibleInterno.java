package cl.transportesrapido.flota.reportes.client;

import java.time.LocalDate;

public record CombustibleInterno(double litros, int costo, LocalDate fecha) {
}
