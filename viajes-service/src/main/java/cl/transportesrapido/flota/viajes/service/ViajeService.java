package cl.transportesrapido.flota.viajes.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.viajes.client.CatalogoClient;
import cl.transportesrapido.flota.viajes.client.ClienteInterno;
import cl.transportesrapido.flota.viajes.client.ClientesClient;
import cl.transportesrapido.flota.viajes.client.ConductorInterno;
import cl.transportesrapido.flota.viajes.client.ConductoresClient;
import cl.transportesrapido.flota.viajes.client.EstadoConductor;
import cl.transportesrapido.flota.viajes.client.EstadoVehiculo;
import cl.transportesrapido.flota.viajes.client.ServicioInterno;
import cl.transportesrapido.flota.viajes.client.VehiculoInterno;
import cl.transportesrapido.flota.viajes.client.VehiculosClient;
import cl.transportesrapido.flota.viajes.dto.AsignacionRequest;
import cl.transportesrapido.flota.viajes.dto.ViajeRequest;
import cl.transportesrapido.flota.viajes.dto.ViajeResponse;
import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.model.Viaje;
import cl.transportesrapido.flota.viajes.repository.CargaCombustibleRepository;
import cl.transportesrapido.flota.viajes.repository.ViajeRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ViajeService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final int KM_INTERVALO_MANTENCION = 20000;

    private final ViajeRepository viajes;
    private final CargaCombustibleRepository cargas;
    private final ClientesClient clientes;
    private final CatalogoClient catalogo;
    private final VehiculosClient vehiculos;
    private final ConductoresClient conductores;

    @Transactional(readOnly = true)
    public List<ViajeResponse> listar(Long clienteId, Long conductorId, EstadoViaje estado) {
        List<Viaje> base;
        if (clienteId != null) {
            base = viajes.findByClienteIdOrderByIdAsc(clienteId);
        } else if (conductorId != null) {
            base = viajes.findByConductorIdOrderByIdAsc(conductorId);
        } else {
            base = viajes.findAll(Sort.by("id"));
        }
        return base.stream()
                .filter(v -> estado == null || v.getEstado() == estado)
                .map(ViajeResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ViajeResponse obtener(Long id) {
        return ViajeResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public boolean enUso(Long clienteId, String servicio, String patente, Long conductorId) {
        if (clienteId != null) {
            return viajes.existsByClienteId(clienteId);
        }
        if (servicio != null) {
            return viajes.existsByServicioCodigo(servicio.trim().toUpperCase());
        }
        if (patente != null) {
            String p = patente.trim().toUpperCase();
            return viajes.existsByPatente(p) || cargas.existsByPatente(p);
        }
        if (conductorId != null) {
            return viajes.existsByConductorId(conductorId) || cargas.existsByConductorId(conductorId);
        }
        throw new ReglaNegocioException("Debe indicar un criterio de consulta");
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
        String patente = req.patente().trim().toUpperCase();
        VehiculoInterno vehiculo = vehiculos.obtener(patente);
        ConductorInterno conductor = conductores.obtener(req.conductorId());

        if (vehiculo.estado() != EstadoVehiculo.DISPONIBLE) {
            throw new ReglaNegocioException("El vehículo " + patente + " no está disponible (estado: " + vehiculo.estado() + ")");
        }
        if (vehiculo.requiereMantencion()) {
            throw new ReglaNegocioException("El vehículo " + patente + " superó los " + KM_INTERVALO_MANTENCION + " km desde su última mantención");
        }
        if (conductor.estado() != EstadoConductor.DISPONIBLE) {
            throw new ReglaNegocioException("El conductor " + conductor.nombre() + " no está disponible (estado: " + conductor.estado() + ")");
        }

        v.setPatente(patente);
        v.setConductorId(conductor.id());
        v.setConductorNombre(conductor.nombre());
        v.setEstado(EstadoViaje.ASIGNADO);
        viajes.saveAndFlush(v);

        vehiculos.cambiarEstado(patente, EstadoVehiculo.EN_VIAJE, null);
        try {
            conductores.cambiarEstado(conductor.id(), EstadoConductor.EN_VIAJE, false);
        } catch (RuntimeException e) {
            compensar(() -> vehiculos.cambiarEstado(patente, EstadoVehiculo.DISPONIBLE, null));
            throw e;
        }
        return ViajeResponse.de(v);
    }

    @Transactional
    public ViajeResponse cancelar(Long id) {
        Viaje v = buscar(id);
        if (v.getEstado() != EstadoViaje.SOLICITADO && v.getEstado() != EstadoViaje.ASIGNADO) {
            throw new ReglaNegocioException("Solo se puede cancelar un viaje SOLICITADO o ASIGNADO");
        }
        String patente = v.getPatente();
        Long conductorId = v.getConductorId();
        v.setPatente(null);
        v.setConductorId(null);
        v.setConductorNombre(null);
        v.setEstado(EstadoViaje.CANCELADO);
        viajes.saveAndFlush(v);

        if (patente != null) {
            vehiculos.cambiarEstado(patente, EstadoVehiculo.DISPONIBLE, null);
        }
        if (conductorId != null) {
            try {
                conductores.cambiarEstado(conductorId, EstadoConductor.DISPONIBLE, false);
            } catch (RuntimeException e) {
                if (patente != null) {
                    compensar(() -> vehiculos.cambiarEstado(patente, EstadoVehiculo.EN_VIAJE, null));
                }
                throw e;
            }
        }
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
        v.setRetrasado(!v.getNovedades().isEmpty());
        v.setEstado(EstadoViaje.ENTREGADO);
        viajes.saveAndFlush(v);

        String patente = v.getPatente();
        vehiculos.cambiarEstado(patente, EstadoVehiculo.DISPONIBLE, v.getKmEstimado());
        try {
            conductores.cambiarEstado(v.getConductorId(), EstadoConductor.DISPONIBLE, true);
        } catch (RuntimeException e) {
            compensar(() -> vehiculos.cambiarEstado(patente, EstadoVehiculo.EN_VIAJE, null));
            throw e;
        }
    }

    private void aplicarDatos(Viaje v, ViajeRequest req) {
        if (req.origen().trim().equalsIgnoreCase(req.destino().trim())) {
            throw new ReglaNegocioException("El origen y el destino no pueden ser iguales");
        }
        ClienteInterno cliente = clientes.obtener(req.clienteId());
        ServicioInterno servicio = catalogo.obtener(req.servicio().trim().toUpperCase());
        v.setClienteId(cliente.id());
        v.setClienteNombre(cliente.nombre());
        v.setServicioCodigo(servicio.codigo());
        v.setServicioNombre(servicio.nombre());
        v.setOrigen(req.origen().trim());
        v.setDestino(req.destino().trim());
        v.setCarga(req.carga().trim());
        v.setKmEstimado(req.kmEstimado());
        v.setCosto(servicio.tarifaBase() + servicio.tarifaKm() * req.kmEstimado());
    }

    private void compensar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException ignorada) {
        }
    }

    private Viaje buscar(Long id) {
        return viajes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Viaje", id));
    }
}
