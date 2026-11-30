package cl.transportesrapido.flota.repository;

import cl.transportesrapido.flota.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
