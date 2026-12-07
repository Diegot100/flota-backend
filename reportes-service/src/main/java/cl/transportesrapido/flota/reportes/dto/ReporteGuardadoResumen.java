package cl.transportesrapido.flota.reportes.dto;

import cl.transportesrapido.flota.reportes.model.ReporteGuardado;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReporteGuardadoResumen(
        Long id,
        String titulo,
        LocalDate desde,
        LocalDate hasta,
        String generadoPor,
        LocalDateTime generadoEn,
        int facturasEmitidas,
        long total) {

    public static ReporteGuardadoResumen de(ReporteGuardado r) {
        return new ReporteGuardadoResumen(r.getId(), r.getTitulo(), r.getDesde(), r.getHasta(),
                r.getGeneradoPor(), r.getGeneradoEn(), r.getFacturasEmitidas(), r.getTotal());
    }
}
