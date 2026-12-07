package cl.transportesrapido.flota.viajes.config;

import cl.transportesrapido.flota.viajes.model.CargaCombustible;
import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.model.Viaje;
import cl.transportesrapido.flota.viajes.repository.CargaCombustibleRepository;
import cl.transportesrapido.flota.viajes.repository.ViajeRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class ViajeSeeder implements CommandLineRunner {

    private final ViajeRepository viajes;
    private final CargaCombustibleRepository cargas;

    @Override
    public void run(String... args) {
        if (viajes.count() > 0) {
            return;
        }
        Viaje v1 = viaje(1L, "Comercial Andes SpA", "Santiago", "Concepción", "TR001", "Carga completa", 150000, 2500,
                "Repuestos industriales", 520, EstadoViaje.ENTREGADO, "EF9012", 3L, "Iván Peña", 6);
        Viaje v2 = viaje(2L, "Distribuidora Sur Ltda.", "Santiago", "Rancagua", "TR002", "Transporte compartido", 80000, 1500,
                "Abarrotes retail", 88, EstadoViaje.EN_TRANSITO, "GH3456", 3L, "Iván Peña", 1);
        viaje(3L, "Constructora Los Robles", "Santiago", "Talca", "TR004", "Carga especial", 200000, 3000,
                "Materiales de construcción refrigerados", 260, EstadoViaje.ASIGNADO, "AB1234", 1L, "Héctor Rojas", 0);
        viaje(1L, "Comercial Andes SpA", "Santiago", "La Serena", "TR003", "Urgente", 250000, 3500,
                "Piezas urgentes de línea productiva", 470, EstadoViaje.SOLICITADO, null, null, null, 0);
        viaje(2L, "Distribuidora Sur Ltda.", "Santiago", "Valparaíso", "TR002", "Transporte compartido", 80000, 1500,
                "Mercadería mixta", 115, EstadoViaje.CANCELADO, null, null, null, 2);

        carga(v1, 180.0, 198000, 6);
        carga(v2, 60.0, 66000, 1);
    }

    private Viaje viaje(Long clienteId, String clienteNombre, String origen, String destino, String codigo, String servicio,
                        int tarifaBase, int tarifaKm, String carga, int km, EstadoViaje estado,
                        String patente, Long conductorId, String conductorNombre, int diasAtras) {
        Viaje v = new Viaje();
        v.setClienteId(clienteId);
        v.setClienteNombre(clienteNombre);
        v.setOrigen(origen);
        v.setDestino(destino);
        v.setServicioCodigo(codigo);
        v.setServicioNombre(servicio);
        v.setCarga(carga);
        v.setKmEstimado(km);
        v.setCosto(tarifaBase + tarifaKm * km);
        v.setEstado(estado);
        v.setPatente(patente);
        v.setConductorId(conductorId);
        v.setConductorNombre(conductorNombre);
        v.setFecha(LocalDate.now().minusDays(diasAtras));
        return viajes.save(v);
    }

    private void carga(Viaje viaje, double litros, int costo, int diasAtras) {
        CargaCombustible c = new CargaCombustible();
        c.setViajeId(viaje.getId());
        c.setPatente(viaje.getPatente());
        c.setConductorId(viaje.getConductorId());
        c.setLitros(litros);
        c.setCosto(costo);
        c.setFecha(LocalDate.now().minusDays(diasAtras));
        cargas.save(c);
    }
}
