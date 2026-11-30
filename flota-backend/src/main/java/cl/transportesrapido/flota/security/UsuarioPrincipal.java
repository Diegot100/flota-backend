package cl.transportesrapido.flota.security;

import cl.transportesrapido.flota.model.Rol;
import cl.transportesrapido.flota.model.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String nombre;
    private final Rol rol;
    private final Long clienteId;
    private final Long conductorId;
    private final boolean activo;

    private UsuarioPrincipal(Usuario u) {
        this.id = u.getId();
        this.username = u.getUsername();
        this.password = u.getPassword();
        this.nombre = u.getNombre();
        this.rol = u.getRol();
        this.clienteId = u.getCliente() == null ? null : u.getCliente().getId();
        this.conductorId = u.getConductor() == null ? null : u.getConductor().getId();
        this.activo = u.isActivo();
    }

    public static UsuarioPrincipal de(Usuario u) {
        return new UsuarioPrincipal(u);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Rol getRol() {
        return rol;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public Long getConductorId() {
        return conductorId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
