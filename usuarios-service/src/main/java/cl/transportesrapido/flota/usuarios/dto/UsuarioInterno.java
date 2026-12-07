package cl.transportesrapido.flota.usuarios.dto;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.usuarios.model.Usuario;

public record UsuarioInterno(
        Long id,
        String username,
        String nombre,
        Rol rol,
        Long clienteId,
        Long conductorId,
        boolean activo) {

    public static UsuarioInterno de(Usuario u) {
        return new UsuarioInterno(u.getId(), u.getUsername(), u.getNombre(), u.getRol(),
                u.getClienteId(), u.getConductorId(), u.isActivo());
    }
}
