package cl.transportesrapido.flota.usuarios.config;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.usuarios.model.Usuario;
import cl.transportesrapido.flota.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class UsuarioSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    @Value("${app.seed.password:}")
    private String passwordDemo;

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return;
        }
        if (passwordDemo == null || passwordDemo.isBlank()) {
            throw new IllegalStateException("Define SEED_PASSWORD para cargar los usuarios de demostración");
        }

        crear("admin", "Administrador del sistema", Rol.ADMIN, null, null);
        crear("supervisor", "Supervisor de ruta", Rol.SUPERVISOR, null, null);
        crear("jefe", "Jefe de flota", Rol.JEFE, null, null);
        crear("mantencion", "Encargado de mantenimiento", Rol.MANTENIMIENTO, null, null);

        crear("andes", "Comercial Andes SpA", Rol.CLIENTE, 1L, null);
        crear("sur", "Distribuidora Sur Ltda.", Rol.CLIENTE, 2L, null);
        crear("robles", "Constructora Los Robles", Rol.CLIENTE, 3L, null);

        crear("hector", "Héctor Rojas", Rol.CONDUCTOR, null, 1L);
        crear("marcela", "Marcela Toro", Rol.CONDUCTOR, null, 2L);
        crear("ivan", "Iván Peña", Rol.CONDUCTOR, null, 3L);
    }

    private void crear(String username, String nombre, Rol rol, Long clienteId, Long conductorId) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(encoder.encode(passwordDemo));
        u.setNombre(nombre);
        u.setRol(rol);
        u.setClienteId(clienteId);
        u.setConductorId(conductorId);
        usuarios.save(u);
    }
}
