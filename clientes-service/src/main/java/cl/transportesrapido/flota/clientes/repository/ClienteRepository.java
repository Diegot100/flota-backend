package cl.transportesrapido.flota.clientes.repository;

import cl.transportesrapido.flota.clientes.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
