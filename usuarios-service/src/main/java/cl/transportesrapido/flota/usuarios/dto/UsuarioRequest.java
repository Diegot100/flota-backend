package cl.transportesrapido.flota.usuarios.dto;

import cl.transportesrapido.flota.common.seguridad.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 60, message = "El nombre de usuario admite hasta 60 caracteres") String username,
        @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres") String password,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres") String nombre,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        Long clienteId,
        Long conductorId,
        Boolean activo) {
}
