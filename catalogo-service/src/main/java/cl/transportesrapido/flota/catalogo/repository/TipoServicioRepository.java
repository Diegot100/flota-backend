package cl.transportesrapido.flota.catalogo.repository;

import cl.transportesrapido.flota.catalogo.model.TipoServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoServicioRepository extends JpaRepository<TipoServicio, String> {
}
