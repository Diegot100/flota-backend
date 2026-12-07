package cl.transportesrapido.flota.vehiculos.config;

import cl.transportesrapido.flota.vehiculos.model.EstadoVehiculo;
import cl.transportesrapido.flota.vehiculos.model.Vehiculo;
import cl.transportesrapido.flota.vehiculos.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class VehiculoSeeder implements CommandLineRunner {

    private final VehiculoRepository vehiculos;

    @Override
    public void run(String... args) {
        if (vehiculos.count() > 0) {
            return;
        }
        crear("AB1234", "Volvo", "FH 500", 2020, "Tracto", 30000, 145000, 130000, EstadoVehiculo.EN_VIAJE);
        crear("CD5678", "Scania", "R 450", 2019, "Tracto", 28000, 180000, 160000, EstadoVehiculo.EN_MANTENIMIENTO);
        crear("EF9012", "Mercedes", "Actros 2545", 2021, "Tracto", 32000, 95000, 90000, EstadoVehiculo.DISPONIBLE);
        crear("GH3456", "MAN", "TGS 480", 2018, "Tracto", 26000, 210000, 185000, EstadoVehiculo.EN_VIAJE);
        crear("IJ7890", "Ford", "Cargo 816", 2020, "Camion", 8000, 65000, 60000, EstadoVehiculo.EN_TALLER);
    }

    private void crear(String patente, String marca, String modelo, int anio, String tipo,
                       int capacidad, int km, int kmUltMant, EstadoVehiculo estado) {
        Vehiculo v = new Vehiculo();
        v.setPatente(patente);
        v.setMarca(marca);
        v.setModelo(modelo);
        v.setAnio(anio);
        v.setTipo(tipo);
        v.setCapacidad(capacidad);
        v.setKm(km);
        v.setKmUltMant(kmUltMant);
        v.setEstado(estado);
        vehiculos.save(v);
    }
}
