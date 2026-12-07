package cl.transportesrapido.flota.common.seguridad;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record UsuarioAutenticado(
        Long id,
        String username,
        String nombre,
        Rol rol,
        Long clienteId,
        Long conductorId) {

    public Collection<? extends GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }
}
