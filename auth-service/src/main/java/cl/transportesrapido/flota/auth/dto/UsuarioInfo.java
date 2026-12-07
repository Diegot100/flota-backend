package cl.transportesrapido.flota.auth.dto;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;

public record UsuarioInfo(
        Long id,
        String username,
        String nombre,
        Rol rol,
        Long clienteId,
        Long conductorId) {

    public static UsuarioInfo de(UsuarioAutenticado u) {
        return new UsuarioInfo(u.id(), u.username(), u.nombre(), u.rol(), u.clienteId(), u.conductorId());
    }
}
