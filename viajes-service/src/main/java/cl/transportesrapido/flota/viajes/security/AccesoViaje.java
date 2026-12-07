package cl.transportesrapido.flota.viajes.security;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import cl.transportesrapido.flota.viajes.dto.ViajeResponse;
import cl.transportesrapido.flota.viajes.service.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccesoViaje {

    private final ViajeService viajes;

    public void verificarLectura(UsuarioAutenticado usuario, ViajeResponse viaje) {
        if (usuario.rol() == Rol.CLIENTE && !coincide(usuario.clienteId(), viaje.clienteId())) {
            throw new AccessDeniedException("El viaje pertenece a otro cliente");
        }
        if (usuario.rol() == Rol.CONDUCTOR && !coincide(usuario.conductorId(), viaje.conductorId())) {
            throw new AccessDeniedException("El viaje está asignado a otro conductor");
        }
    }

    public void verificarConductor(UsuarioAutenticado usuario, Long viajeId) {
        if (usuario.rol() == Rol.CONDUCTOR) {
            verificarLectura(usuario, viajes.obtener(viajeId));
        }
    }

    public Long clienteDelAlcance(UsuarioAutenticado usuario) {
        if (usuario.rol() != Rol.CLIENTE) {
            return null;
        }
        if (usuario.clienteId() == null) {
            throw new AccessDeniedException("El usuario no está asociado a un cliente");
        }
        return usuario.clienteId();
    }

    public Long conductorDelAlcance(UsuarioAutenticado usuario) {
        if (usuario.rol() != Rol.CONDUCTOR) {
            return null;
        }
        if (usuario.conductorId() == null) {
            throw new AccessDeniedException("El usuario no está asociado a un conductor");
        }
        return usuario.conductorId();
    }

    private boolean coincide(Long a, Long b) {
        return a != null && a.equals(b);
    }
}
