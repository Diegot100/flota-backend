package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.Rol;
import cl.transportesrapido.flota.security.UsuarioPrincipal;

public record UsuarioInfo(
        Long id,
        String username,
        String nombre,
        Rol rol,
        Long clienteId,
        Long conductorId) {

    public static UsuarioInfo de(UsuarioPrincipal p) {
        return new UsuarioInfo(p.getId(), p.getUsername(), p.getNombre(), p.getRol(), p.getClienteId(), p.getConductorId());
    }
}
