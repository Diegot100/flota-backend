package cl.transportesrapido.flota.facturacion.repository;

import cl.transportesrapido.flota.facturacion.model.NotaCredito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaCreditoRepository extends JpaRepository<NotaCredito, Long> {
}
