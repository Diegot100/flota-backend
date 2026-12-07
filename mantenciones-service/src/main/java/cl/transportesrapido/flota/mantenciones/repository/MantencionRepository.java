package cl.transportesrapido.flota.mantenciones.repository;

import cl.transportesrapido.flota.mantenciones.model.Mantencion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MantencionRepository extends JpaRepository<Mantencion, Long> {

    List<Mantencion> findByPatenteOrderByIdAsc(String patente);
}
