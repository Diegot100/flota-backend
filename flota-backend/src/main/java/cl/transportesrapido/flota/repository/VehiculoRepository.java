package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, String> {
}
