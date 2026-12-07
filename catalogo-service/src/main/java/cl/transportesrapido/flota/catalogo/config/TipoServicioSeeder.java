package cl.transportesrapido.flota.catalogo.config;

import cl.transportesrapido.flota.catalogo.model.TipoServicio;
import cl.transportesrapido.flota.catalogo.repository.TipoServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class TipoServicioSeeder implements CommandLineRunner {

    private final TipoServicioRepository servicios;

    @Override
    public void run(String... args) {
        if (servicios.count() > 0) {
            return;
        }
        crear("TR001", "Carga completa", "Servicio dedicado para un solo cliente.", 150000, 2500);
        crear("TR002", "Transporte compartido", "Varias cargas de diferentes clientes.", 80000, 1500);
        crear("TR003", "Urgente", "Servicio prioritario con entrega en 24 horas.", 250000, 3500);
        crear("TR004", "Carga especial", "Productos que requieren condiciones especiales (temperatura, fragilidad).", 200000, 3000);
    }

    private void crear(String codigo, String nombre, String descripcion, int base, int km) {
        TipoServicio s = new TipoServicio();
        s.setCodigo(codigo);
        s.setNombre(nombre);
        s.setDescripcion(descripcion);
        s.setTarifaBase(base);
        s.setTarifaKm(km);
        servicios.save(s);
    }
}
