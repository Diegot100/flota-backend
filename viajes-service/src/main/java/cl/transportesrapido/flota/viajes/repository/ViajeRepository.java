package cl.transportesrapido.flota.viajes.repository;

import cl.transportesrapido.flota.viajes.model.Viaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {

    List<Viaje> findByClienteIdOrderByIdAsc(Long clienteId);

    List<Viaje> findByConductorIdOrderByIdAsc(Long conductorId);

    boolean existsByClienteId(Long clienteId);

    boolean existsByServicioCodigo(String servicioCodigo);

    boolean existsByPatente(String patente);

    boolean existsByConductorId(Long conductorId);
}
