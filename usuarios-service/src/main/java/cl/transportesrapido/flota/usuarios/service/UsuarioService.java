package cl.transportesrapido.flota.usuarios.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.usuarios.dto.UsuarioInterno;
import cl.transportesrapido.flota.usuarios.dto.UsuarioRequest;
import cl.transportesrapido.flota.usuarios.dto.UsuarioResponse;
import cl.transportesrapido.flota.usuarios.model.Usuario;
import cl.transportesrapido.flota.usuarios.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> usuarios = rol == null
                ? repo.findAll(Sort.by("id"))
                : repo.findByRolOrderByIdAsc(rol);
        return usuarios.stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario");
        }
        String username = req.username().trim();
        if (repo.existsByUsername(username)) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre de usuario " + username);
        }
        validarVinculos(req);
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(encoder.encode(req.password()));
        aplicar(u, req);
        return UsuarioResponse.de(repo.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req, Long solicitanteId) {
        Usuario u = buscar(id);
        String username = req.username().trim();
        if (repo.existsByUsernameAndIdNot(username, id)) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre de usuario " + username);
        }
        validarVinculos(req);
        boolean quedaActivo = req.activo() == null || req.activo();
        if (id.equals(solicitanteId) && (!quedaActivo || req.rol() != Rol.ADMIN)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta ni quitarte el rol de administrador");
        }
        u.setUsername(username);
        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(encoder.encode(req.password()));
        }
        aplicar(u, req);
        return UsuarioResponse.de(repo.save(u));
    }

    @Transactional
    public void eliminar(Long id, Long solicitanteId) {
        if (id.equals(solicitanteId)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        repo.delete(buscar(id));
    }

    @Transactional(readOnly = true)
    public UsuarioInterno verificar(String username, String password) {
        Usuario u = repo.findByUsername(username).orElse(null);
        if (u == null || !u.isActivo() || !encoder.matches(password, u.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        return UsuarioInterno.de(u);
    }

    @Transactional(readOnly = true)
    public UsuarioInterno obtenerInterno(Long id) {
        return UsuarioInterno.de(buscar(id));
    }

    private Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private void validarVinculos(UsuarioRequest req) {
        if (req.rol() == Rol.CLIENTE && req.clienteId() == null) {
            throw new ReglaNegocioException("Un usuario con rol CLIENTE debe estar vinculado a un cliente");
        }
        if (req.rol() == Rol.CONDUCTOR && req.conductorId() == null) {
            throw new ReglaNegocioException("Un usuario con rol CONDUCTOR debe estar vinculado a un conductor");
        }
    }

    private void aplicar(Usuario u, UsuarioRequest req) {
        u.setNombre(req.nombre().trim());
        u.setRol(req.rol());
        u.setClienteId(req.rol() == Rol.CLIENTE ? req.clienteId() : null);
        u.setConductorId(req.rol() == Rol.CONDUCTOR ? req.conductorId() : null);
        u.setActivo(req.activo() == null || req.activo());
    }
}
