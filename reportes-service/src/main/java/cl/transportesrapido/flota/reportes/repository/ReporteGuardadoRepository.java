package cl.transportesrapido.flota.reportes.repository;

import cl.transportesrapido.flota.reportes.model.ReporteGuardado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteGuardadoRepository extends JpaRepository<ReporteGuardado, Long> {
}
