package cl.transportesrapido.flota.config;

import cl.transportesrapido.flota.model.Cliente;
import cl.transportesrapido.flota.model.Conductor;
import cl.transportesrapido.flota.model.Rol;
import cl.transportesrapido.flota.model.Usuario;
import cl.transportesrapido.flota.repository.ClienteRepository;
import cl.transportesrapido.flota.repository.ConductorRepository;
import cl.transportesrapido.flota.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class UsuarioSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final ConductorRepository conductores;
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

        crearCliente("andes", "Comercial Andes SpA");
        crearCliente("sur", "Distribuidora Sur Ltda.");
        crearCliente("robles", "Constructora Los Robles");

        crearConductor("hector", "Héctor Rojas");
        crearConductor("marcela", "Marcela Toro");
        crearConductor("ivan", "Iván Peña");
    }

    private void crearCliente(String username, String nombre) {
        Cliente cliente = clientes.findAll().stream()
                .filter(c -> c.getNombre().equals(nombre))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No existe el cliente " + nombre));
        crear(username, cliente.getNombre(), Rol.CLIENTE, cliente, null);
    }

    private void crearConductor(String username, String nombre) {
        Conductor conductor = conductores.findAll().stream()
                .filter(c -> c.getNombre().equals(nombre))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No existe el conductor " + nombre));
        crear(username, conductor.getNombre(), Rol.CONDUCTOR, null, conductor);
    }

    private void crear(String username, String nombre, Rol rol, Cliente cliente, Conductor conductor) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(encoder.encode(passwordDemo));
        u.setNombre(nombre);
        u.setRol(rol);
        u.setCliente(cliente);
        u.setConductor(conductor);
        usuarios.save(u);
    }
}
