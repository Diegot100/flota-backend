package cl.transportesrapido.flota.facturacion.repository;

import cl.transportesrapido.flota.facturacion.model.EstadoFactura;
import cl.transportesrapido.flota.facturacion.model.Factura;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    List<Factura> findByClienteIdOrderByIdAsc(Long clienteId);

    boolean existsByViajeIdAndEstadoIn(Long viajeId, Collection<EstadoFactura> estados);
}
