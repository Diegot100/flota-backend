package cl.transportesrapido.flota.reportes.dto;

import java.time.LocalDate;
import java.util.Map;

public record ReporteOperacion(
        LocalDate desde,
        LocalDate hasta,
        int viajesTotales,
        Map<String, Long> viajesPorEstado,
        long kmEntregados,
        double litros,
        long costoCombustible,
        double costoCombustiblePorKm) {
}
