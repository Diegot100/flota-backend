package cl.transportesrapido.flota.usuarios.repository;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.usuarios.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    List<Usuario> findByRolOrderByIdAsc(Rol rol);
}
