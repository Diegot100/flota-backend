package cl.transportesrapido.flota.mantenciones.config;

import cl.transportesrapido.flota.mantenciones.model.EstadoMantencion;
import cl.transportesrapido.flota.mantenciones.model.Mantencion;
import cl.transportesrapido.flota.mantenciones.model.TipoMantencion;
import cl.transportesrapido.flota.mantenciones.repository.MantencionRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class MantencionSeeder implements CommandLineRunner {

    private final MantencionRepository mantenciones;

    @Override
    public void run(String... args) {
        if (mantenciones.count() > 0) {
            return;
        }
        crear("CD5678", TipoMantencion.CORRECTIVO, "Falla en sistema de frenos", LocalDate.now().minusDays(4), EstadoMantencion.EN_CURSO);
        crear("IJ7890", TipoMantencion.CORRECTIVO, "Revisión de motor", LocalDate.now().minusDays(7), EstadoMantencion.EN_CURSO);
        crear("GH3456", TipoMantencion.PREVENTIVO, "Cambio de aceite y filtros (210.000 km)", LocalDate.now().plusDays(3), EstadoMantencion.PROGRAMADO);
    }

    private void crear(String patente, TipoMantencion tipo, String detalle, LocalDate fecha, EstadoMantencion estado) {
        Mantencion m = new Mantencion();
        m.setPatente(patente);
        m.setTipo(tipo);
        m.setDetalle(detalle);
        m.setFecha(fecha);
        m.setEstado(estado);
        mantenciones.save(m);
    }
}
