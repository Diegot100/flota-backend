package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.Mantencion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MantencionRepository extends JpaRepository<Mantencion, Long> {

    List<Mantencion> findByVehiculoPatente(String patente);
}
