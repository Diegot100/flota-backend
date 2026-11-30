package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.Viaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {

    List<Viaje> findByClienteId(Long clienteId);

    List<Viaje> findByConductorId(Long conductorId);
}
