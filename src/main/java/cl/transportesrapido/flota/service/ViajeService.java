package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.AsignacionRequest;
import cl.transportesrapido.flota.dto.ViajeRequest;
import cl.transportesrapido.flota.dto.ViajeResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.exception.ReglaNegocioException;
import cl.transportesrapido.flota.model.Cliente;
import cl.transportesrapido.flota.model.Conductor;
import cl.transportesrapido.flota.model.EstadoConductor;
import cl.transportesrapido.flota.model.EstadoVehiculo;
import cl.transportesrapido.flota.model.EstadoViaje;
import cl.transportesrapido.flota.model.TipoServicio;
import cl.transportesrapido.flota.model.Vehiculo;
import cl.transportesrapido.flota.model.Viaje;
import cl.transportesrapido.flota.repository.ClienteRepository;
import cl.transportesrapido.flota.repository.ConductorRepository;
import cl.transportesrapido.flota.repository.TipoServicioRepository;
import cl.transportesrapido.flota.repository.VehiculoRepository;
import cl.transportesrapido.flota.repository.ViajeRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ViajeService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ViajeRepository viajes;
    private final ClienteRepository clientes;
    private final TipoServicioRepository servicios;
    private final VehiculoRepository vehiculos;
    private final ConductorRepository conductores;

    @Transactional(readOnly = true)
    public List<ViajeResponse> listar(Long clienteId, Long conductorId, EstadoViaje estado) {
        List<Viaje> base;
        if (clienteId != null) {
            base = viajes.findByClienteId(clienteId);
        } else if (conductorId != null) {
            base = viajes.findByConductorId(conductorId);
        } else {
            base = viajes.findAll();
        }
        return base.stream()
                .filter(v -> estado == null || v.getEstado() == estado)
                .sorted(Comparator.comparing(Viaje::getId))
                .map(ViajeResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ViajeResponse obtener(Long id) {
        return ViajeResponse.de(buscar(id));
    }

    @Transactional
    public ViajeResponse solicitar(ViajeRequest req) {
        Viaje v = new Viaje();
        v.setEstado(EstadoViaje.SOLICITADO);
        v.setFecha(LocalDate.now());
        aplicarDatos(v, req);
        return ViajeResponse.de(viajes.save(v));
    }

    @Transactional
    public ViajeResponse actualizar(Long id, ViajeRequest req) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.SOLICITADO) {
            throw new ReglaNegocioException("Solo se puede modificar un viaje en estado SOLICITADO");
        }
        aplicarDatos(v, req);
        return ViajeResponse.de(v);
    }

    @Transactional
    public void eliminar(Long id) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.SOLICITADO && v.getEstado() != EstadoViaje.CANCELADO) {
            throw new ReglaNegocioException("Solo se puede eliminar un viaje SOLICITADO o CANCELADO");
        }
        viajes.delete(v);
        viajes.flush();
    }

    @Transactional
    public ViajeResponse asignar(Long id, AsignacionRequest req) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.SOLICITADO) {
            throw new ReglaNegocioException("Solo se puede asignar un viaje en estado SOLICITADO");
        }
        Vehiculo vehiculo = vehiculos.findById(req.patente().trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo", req.patente()));
        Conductor conductor = conductores.findById(req.conductorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Conductor", req.conductorId()));

        if (vehiculo.getEstado() != EstadoVehiculo.DISPONIBLE) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " no está disponible (estado: " + vehiculo.getEstado() + ")");
        }
        if (vehiculo.requiereMantencion()) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " superó los " + Vehiculo.KM_INTERVALO_MANTENCION + " km desde su última mantención");
        }
        if (conductor.getEstado() != EstadoConductor.DISPONIBLE) {
            throw new ReglaNegocioException("El conductor " + conductor.getNombre() + " no está disponible (estado: " + conductor.getEstado() + ")");
        }

        vehiculo.setEstado(EstadoVehiculo.EN_VIAJE);
        conductor.setEstado(EstadoConductor.EN_VIAJE);
        v.setVehiculo(vehiculo);
        v.setConductor(conductor);
        v.setEstado(EstadoViaje.ASIGNADO);
        return ViajeResponse.de(v);
    }

    @Transactional
    public ViajeResponse cancelar(Long id) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.SOLICITADO && v.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ReglaNegocioException("Solo se puede cancelar un viaje SOLICITADO o ASIGNADO");
        }
        if (v.getVehiculo() != null) {
            v.getVehiculo().setEstado(EstadoVehiculo.DISPONIBLE);
        }
        if (v.getConductor() != null) {
            v.getConductor().setEstado(EstadoConductor.DISPONIBLE);
        }
        v.setVehiculo(null);
        v.setConductor(null);
        v.setEstado(EstadoViaje.CANCELADO);
        return ViajeResponse.de(v);
    }

    @Transactional
    public ViajeResponse avanzar(Long id, EstadoViaje destino) {
        Viaje v = buscar(id);
        EstadoViaje actual = v.getEstado();
        if (actual == EstadoViaje.ASIGNADO && destino == EstadoViaje.EN_TRANSITO) {
            v.setEstado(EstadoViaje.EN_TRANSITO);
        } else if (actual == EstadoViaje.EN_TRANSITO && destino == EstadoViaje.ENTREGADO) {
            completar(v);
        } else {
            throw new ReglaNegocioException("Transición no permitida: " + actual + " a " + destino);
        }
        return ViajeResponse.de(v);
    }

    @Transactional
    public ViajeResponse agregarNovedad(Long id, String texto) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.ASIGNADO && v.getEstado() != EstadoViaje.EN_TRANSITO) {
            throw new ReglaNegocioException("Solo se pueden registrar novedades en viajes ASIGNADOS o EN_TRANSITO");
        }
        v.getNovedades().add(texto.trim());
        return ViajeResponse.de(v);
    }

    @Transactional
    public ViajeResponse actualizarUbicacion(Long id, String lugar, String hora) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.EN_TRANSITO) {
            throw new ReglaNegocioException("Solo se puede actualizar la ubicación de un viaje EN_TRANSITO");
        }
        v.setUbicacion(lugar.trim());
        v.setUbicacionHora(hora == null || hora.isBlank() ? LocalTime.now().format(HORA) : hora.trim());
        return ViajeResponse.de(v);
    }

    private void completar(Viaje v) {
        Vehiculo vehiculo = v.getVehiculo();
        Conductor conductor = v.getConductor();
        vehiculo.setKm(vehiculo.getKm() + v.getKmEstimado());
        vehiculo.setEstado(EstadoVehiculo.DISPONIBLE);
        conductor.setEstado(EstadoConductor.DISPONIBLE);
        conductor.setViajesCompletados(conductor.getViajesCompletados() + 1);
        v.setRetrasado(!v.getNovedades().isEmpty());
        v.setEstado(EstadoViaje.ENTREGADO);
    }

    private void aplicarDatos(Viaje v, ViajeRequest req) {
        Cliente cliente = clientes.findById(req.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", req.clienteId()));
        TipoServicio servicio = servicios.findById(req.servicio().trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio", req.servicio()));
        if (req.origen().trim().equalsIgnoreCase(req.destino().trim())) {
            throw new ReglaNegocioException("El origen y el destino no pueden ser iguales");
        }
        v.setCliente(cliente);
        v.setServicio(servicio);
        v.setOrigen(req.origen().trim());
        v.setDestino(req.destino().trim());
        v.setCarga(req.carga().trim());
        v.setKmEstimado(req.kmEstimado());
        v.setCosto(servicio.getTarifaBase() + servicio.getTarifaKm() * req.kmEstimado());
    }

    private Viaje buscar(Long id) {
        return viajes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Viaje", id));
    }
}
