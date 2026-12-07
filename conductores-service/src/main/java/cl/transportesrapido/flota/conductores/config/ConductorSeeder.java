package cl.transportesrapido.flota.conductores.config;

import cl.transportesrapido.flota.conductores.model.Conductor;
import cl.transportesrapido.flota.conductores.model.EstadoConductor;
import cl.transportesrapido.flota.conductores.repository.ConductorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class ConductorSeeder implements CommandLineRunner {

    private final ConductorRepository conductores;

    @Override
    public void run(String... args) {
        if (conductores.count() > 0) {
            return;
        }
        crear("Héctor Rojas", "A5", EstadoConductor.EN_VIAJE, 14);
        crear("Marcela Toro", "A5", EstadoConductor.DISPONIBLE, 9);
        crear("Iván Peña", "A4", EstadoConductor.EN_VIAJE, 21);
        crear("Soledad Vera", "A5", EstadoConductor.DESCANSO, 6);
    }

    private void crear(String nombre, String licencia, EstadoConductor estado, int viajes) {
        Conductor c = new Conductor();
        c.setNombre(nombre);
        c.setLicencia(licencia);
        c.setEstado(estado);
        c.setViajesCompletados(viajes);
        conductores.save(c);
    }
}
