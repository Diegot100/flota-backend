package cl.transportesrapido.flota.viajes.repository;

import cl.transportesrapido.flota.viajes.model.CargaCombustible;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargaCombustibleRepository extends JpaRepository<CargaCombustible, Long> {

    List<CargaCombustible> findByPatenteOrderByIdAsc(String patente);

    List<CargaCombustible> findByConductorIdOrderByIdAsc(Long conductorId);

    boolean existsByPatente(String patente);

    boolean existsByConductorId(Long conductorId);
}
