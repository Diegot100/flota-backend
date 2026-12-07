package cl.transportesrapido.flota.vehiculos.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.interno.ViajesUso;
import cl.transportesrapido.flota.vehiculos.dto.CambioEstadoVehiculoRequest;
import cl.transportesrapido.flota.vehiculos.dto.VehiculoRequest;
import cl.transportesrapido.flota.vehiculos.dto.VehiculoResponse;
import cl.transportesrapido.flota.vehiculos.model.EstadoVehiculo;
import cl.transportesrapido.flota.vehiculos.model.Vehiculo;
import cl.transportesrapido.flota.vehiculos.repository.VehiculoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculos;
    private final ViajesUso viajesUso;

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar() {
        return vehiculos.findAll(Sort.by("patente")).stream().map(VehiculoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> alertasMantencion() {
        return vehiculos.findAll(Sort.by("patente")).stream()
                .filter(Vehiculo::requiereMantencion)
                .map(VehiculoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehiculoResponse obtener(String patente) {
        return VehiculoResponse.de(buscar(patente));
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest req) {
        String patente = req.patente().trim().toUpperCase();
        if (vehiculos.existsById(patente)) {
            throw new ReglaNegocioException("Ya existe un vehículo con la patente " + patente);
        }
        validarKm(req);
        Vehiculo v = new Vehiculo();
        v.setPatente(patente);
        aplicar(v, req);
        v.setEstado(EstadoVehiculo.DISPONIBLE);
        return VehiculoResponse.de(vehiculos.save(v));
    }

    @Transactional
    public VehiculoResponse actualizar(String patente, VehiculoRequest req) {
        Vehiculo v = buscar(patente);
        if (!v.getPatente().equalsIgnoreCase(req.patente().trim())) {
            throw new ReglaNegocioException("La patente del cuerpo no coincide con la de la URL");
        }
        validarKm(req);
        aplicar(v, req);
        return VehiculoResponse.de(v);
    }

    @Transactional
    public void eliminar(String patente) {
        Vehiculo v = buscar(patente);
        if (v.getEstado() == EstadoVehiculo.EN_VIAJE) {
            throw new ReglaNegocioException("No se puede eliminar un vehículo que está en viaje");
        }
        if (viajesUso.vehiculoEnUso(v.getPatente())) {
            throw new ReglaNegocioException("No se puede eliminar el vehículo porque tiene viajes o cargas de combustible asociados");
        }
        vehiculos.delete(v);
        vehiculos.flush();
    }

    @Transactional
    public VehiculoResponse cambiarEstado(String patente, CambioEstadoVehiculoRequest req) {
        Vehiculo v = buscar(patente);
        v.setEstado(req.estado());
        if (req.kmRecorridos() != null) {
            v.setKm(v.getKm() + req.kmRecorridos());
        }
        return VehiculoResponse.de(v);
    }

    @Transactional
    public VehiculoResponse mantencionCompletada(String patente) {
        Vehiculo v = buscar(patente);
        v.setEstado(EstadoVehiculo.DISPONIBLE);
        v.setKmUltMant(v.getKm());
        return VehiculoResponse.de(v);
    }

    private void validarKm(VehiculoRequest req) {
        if (req.kmUltMant() != null && req.kmUltMant() > req.km()) {
            throw new ReglaNegocioException("El km de la última mantención no puede superar el kilometraje actual");
        }
    }

    private void aplicar(Vehiculo v, VehiculoRequest req) {
        v.setMarca(req.marca().trim());
        v.setModelo(req.modelo().trim());
        v.setAnio(req.anio());
        v.setTipo(req.tipo().trim());
        v.setCapacidad(req.capacidad());
        v.setKm(req.km());
        v.setKmUltMant(req.kmUltMant() == null ? req.km() : req.kmUltMant());
    }

    private Vehiculo buscar(String patente) {
        return vehiculos.findById(patente.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo", patente));
    }
}
