package cl.transportesrapido.flota.conductores.repository;

import cl.transportesrapido.flota.conductores.model.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConductorRepository extends JpaRepository<Conductor, Long> {
}
