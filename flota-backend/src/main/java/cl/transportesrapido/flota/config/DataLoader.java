package cl.transportesrapido.flota.config;

import cl.transportesrapido.flota.model.Cliente;
import cl.transportesrapido.flota.model.Conductor;
import cl.transportesrapido.flota.model.EstadoConductor;
import cl.transportesrapido.flota.model.EstadoMantencion;
import cl.transportesrapido.flota.model.EstadoVehiculo;
import cl.transportesrapido.flota.model.EstadoViaje;
import cl.transportesrapido.flota.model.Mantencion;
import cl.transportesrapido.flota.model.TipoMantencion;
import cl.transportesrapido.flota.model.TipoServicio;
import cl.transportesrapido.flota.model.Vehiculo;
import cl.transportesrapido.flota.model.Viaje;
import cl.transportesrapido.flota.repository.ClienteRepository;
import cl.transportesrapido.flota.repository.ConductorRepository;
import cl.transportesrapido.flota.repository.MantencionRepository;
import cl.transportesrapido.flota.repository.TipoServicioRepository;
import cl.transportesrapido.flota.repository.VehiculoRepository;
import cl.transportesrapido.flota.repository.ViajeRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataLoader implements CommandLineRunner {

    private final ClienteRepository clientes;
    private final ConductorRepository conductores;
    private final VehiculoRepository vehiculos;
    private final TipoServicioRepository servicios;
    private final ViajeRepository viajes;
    private final MantencionRepository mantenciones;

    @Override
    public void run(String... args) {
        if (clientes.count() > 0) {
            return;
        }

        TipoServicio tr001 = servicio("TR001", "Carga completa", "Servicio dedicado para un solo cliente.", 150000, 2500);
        TipoServicio tr002 = servicio("TR002", "Transporte compartido", "Varias cargas de diferentes clientes.", 80000, 1500);
        TipoServicio tr003 = servicio("TR003", "Urgente", "Servicio prioritario con entrega en 24 horas.", 250000, 3500);
        TipoServicio tr004 = servicio("TR004", "Carga especial", "Productos que requieren condiciones especiales (temperatura, fragilidad).", 200000, 3000);

        Cliente andes = cliente("Comercial Andes SpA");
        Cliente sur = cliente("Distribuidora Sur Ltda.");
        Cliente robles = cliente("Constructora Los Robles");

        Conductor hector = conductor("Héctor Rojas", "A5", EstadoConductor.EN_VIAJE, 14);
        Conductor marcela = conductor("Marcela Toro", "A5", EstadoConductor.DISPONIBLE, 9);
        Conductor ivan = conductor("Iván Peña", "A4", EstadoConductor.EN_VIAJE, 21);
        conductor("Soledad Vera", "A5", EstadoConductor.DESCANSO, 6);

        Vehiculo ab1234 = vehiculo("AB1234", "Volvo", "FH 500", 2020, "Tracto", 30000, 145000, 130000, EstadoVehiculo.EN_VIAJE);
        Vehiculo cd5678 = vehiculo("CD5678", "Scania", "R 450", 2019, "Tracto", 28000, 180000, 160000, EstadoVehiculo.EN_MANTENIMIENTO);
        Vehiculo ef9012 = vehiculo("EF9012", "Mercedes", "Actros 2545", 2021, "Tracto", 32000, 95000, 90000, EstadoVehiculo.DISPONIBLE);
        Vehiculo gh3456 = vehiculo("GH3456", "MAN", "TGS 480", 2018, "Tracto", 26000, 210000, 185000, EstadoVehiculo.EN_VIAJE);
        Vehiculo ij7890 = vehiculo("IJ7890", "Ford", "Cargo 816", 2020, "Camion", 8000, 65000, 60000, EstadoVehiculo.EN_TALLER);

        viaje(andes, "Santiago", "Concepción", tr001, "Repuestos industriales", 520, EstadoViaje.ENTREGADO, ef9012, ivan, 6);
        viaje(sur, "Santiago", "Rancagua", tr002, "Abarrotes retail", 88, EstadoViaje.EN_TRANSITO, gh3456, ivan, 1);
        viaje(robles, "Santiago", "Talca", tr004, "Materiales de construcción refrigerados", 260, EstadoViaje.ASIGNADO, ab1234, hector, 0);
        viaje(andes, "Santiago", "La Serena", tr003, "Piezas urgentes de línea productiva", 470, EstadoViaje.SOLICITADO, null, null, 0);
        viaje(sur, "Santiago", "Valparaíso", tr002, "Mercadería mixta", 115, EstadoViaje.CANCELADO, null, null, 2);

        mantencion(cd5678, TipoMantencion.CORRECTIVO, "Falla en sistema de frenos", LocalDate.now().minusDays(4), EstadoMantencion.EN_CURSO);
        mantencion(ij7890, TipoMantencion.CORRECTIVO, "Revisión de motor", LocalDate.now().minusDays(7), EstadoMantencion.EN_CURSO);
        mantencion(gh3456, TipoMantencion.PREVENTIVO, "Cambio de aceite y filtros (210.000 km)", LocalDate.now().plusDays(3), EstadoMantencion.PROGRAMADO);
    }

    private TipoServicio servicio(String codigo, String nombre, String descripcion, int base, int km) {
        TipoServicio s = new TipoServicio();
        s.setCodigo(codigo);
        s.setNombre(nombre);
        s.setDescripcion(descripcion);
        s.setTarifaBase(base);
        s.setTarifaKm(km);
        return servicios.save(s);
    }

    private Cliente cliente(String nombre) {
        Cliente c = new Cliente();
        c.setNombre(nombre);
        return clientes.save(c);
    }

    private Conductor conductor(String nombre, String licencia, EstadoConductor estado, int viajes) {
        Conductor c = new Conductor();
        c.setNombre(nombre);
        c.setLicencia(licencia);
        c.setEstado(estado);
        c.setViajesCompletados(viajes);
        return conductores.save(c);
    }

    private Vehiculo vehiculo(String patente, String marca, String modelo, int anio, String tipo, int capacidad, int km, int kmUltMant, EstadoVehiculo estado) {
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
        return vehiculos.save(v);
    }

    private void viaje(Cliente cliente, String origen, String destino, TipoServicio servicio, String carga, int km,
                       EstadoViaje estado, Vehiculo vehiculo, Conductor conductor, int diasAtras) {
        Viaje v = new Viaje();
        v.setCliente(cliente);
        v.setOrigen(origen);
        v.setDestino(destino);
        v.setServicio(servicio);
        v.setCarga(carga);
        v.setKmEstimado(km);
        v.setCosto(servicio.getTarifaBase() + servicio.getTarifaKm() * km);
        v.setEstado(estado);
        v.setVehiculo(vehiculo);
        v.setConductor(conductor);
        v.setFecha(LocalDate.now().minusDays(diasAtras));
        viajes.save(v);
    }

    private void mantencion(Vehiculo vehiculo, TipoMantencion tipo, String detalle, LocalDate fecha, EstadoMantencion estado) {
        Mantencion m = new Mantencion();
        m.setVehiculo(vehiculo);
        m.setTipo(tipo);
        m.setDetalle(detalle);
        m.setFecha(fecha);
        m.setEstado(estado);
        mantenciones.save(m);
    }
}
