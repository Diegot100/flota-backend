package cl.transportesrapido.flota.clientes.config;

import cl.transportesrapido.flota.clientes.model.Cliente;
import cl.transportesrapido.flota.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class ClienteSeeder implements CommandLineRunner {

    private final ClienteRepository clientes;

    @Override
    public void run(String... args) {
        if (clientes.count() > 0) {
            return;
        }
        crear("Comercial Andes SpA");
        crear("Distribuidora Sur Ltda.");
        crear("Constructora Los Robles");
    }

    private void crear(String nombre) {
        Cliente c = new Cliente();
        c.setNombre(nombre);
        clientes.save(c);
    }
}
