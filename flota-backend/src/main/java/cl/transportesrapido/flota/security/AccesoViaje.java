package cl.transportesrapido.flota.security;

import cl.transportesrapido.flota.dto.ViajeResponse;
import cl.transportesrapido.flota.model.Rol;
import cl.transportesrapido.flota.service.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccesoViaje {

    private final ViajeService viajes;

    public void verificarLectura(UsuarioPrincipal usuario, ViajeResponse viaje) {
        if (usuario.getRol() == Rol.CLIENTE && !coincide(usuario.getClienteId(), viaje.clienteId())) {
            throw new AccessDeniedException("El viaje pertenece a otro cliente");
        }
        if (usuario.getRol() == Rol.CONDUCTOR && !coincide(usuario.getConductorId(), viaje.conductorId())) {
            throw new AccessDeniedException("El viaje está asignado a otro conductor");
        }
    }

    public void verificarConductor(UsuarioPrincipal usuario, Long viajeId) {
        if (usuario.getRol() == Rol.CONDUCTOR) {
            verificarLectura(usuario, viajes.obtener(viajeId));
        }
    }

    public Long clienteDelAlcance(UsuarioPrincipal usuario) {
        if (usuario.getRol() != Rol.CLIENTE) {
            return null;
        }
        if (usuario.getClienteId() == null) {
            throw new AccessDeniedException("El usuario no está asociado a un cliente");
        }
        return usuario.getClienteId();
    }

    public Long conductorDelAlcance(UsuarioPrincipal usuario) {
        if (usuario.getRol() != Rol.CONDUCTOR) {
            return null;
        }
        if (usuario.getConductorId() == null) {
            throw new AccessDeniedException("El usuario no está asociado a un conductor");
        }
        return usuario.getConductorId();
    }

    private boolean coincide(Long a, Long b) {
        return a != null && a.equals(b);
    }
}
