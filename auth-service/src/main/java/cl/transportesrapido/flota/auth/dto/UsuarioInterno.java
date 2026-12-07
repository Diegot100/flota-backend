package cl.transportesrapido.flota.auth.dto;

import cl.transportesrapido.flota.common.seguridad.Rol;

public record UsuarioInterno(
        Long id,
        String username,
        String nombre,
        Rol rol,
        Long clienteId,
        Long conductorId,
        boolean activo) {
}
