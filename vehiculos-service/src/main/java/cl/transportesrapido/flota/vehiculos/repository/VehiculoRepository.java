package cl.transportesrapido.flota.vehiculos.repository;

import cl.transportesrapido.flota.vehiculos.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, String> {
}
