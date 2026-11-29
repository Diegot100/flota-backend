package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.CargaCombustible;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargaCombustibleRepository extends JpaRepository<CargaCombustible, Long> {

    List<CargaCombustible> findByVehiculoPatente(String patente);

    List<CargaCombustible> findByConductorId(Long conductorId);
}
