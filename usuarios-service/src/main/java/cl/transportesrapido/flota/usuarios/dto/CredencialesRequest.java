package cl.transportesrapido.flota.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record CredencialesRequest(
        @NotBlank(message = "El usuario es obligatorio") String username,
        @NotBlank(message = "La contraseña es obligatoria") String password) {
}
