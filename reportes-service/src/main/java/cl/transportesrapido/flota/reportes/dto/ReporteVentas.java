package cl.transportesrapido.flota.reportes.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteVentas(
        LocalDate desde,
        LocalDate hasta,
        int facturasEmitidas,
        int facturasAnuladas,
        long neto,
        long iva,
        long total,
        long montoAnulado,
        List<LineaCliente> ventasPorCliente,
        List<LineaServicio> ventasPorServicio) {
}
