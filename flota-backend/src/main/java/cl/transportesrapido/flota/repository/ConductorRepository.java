package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConductorRepository extends JpaRepository<Conductor, Long> {
}
