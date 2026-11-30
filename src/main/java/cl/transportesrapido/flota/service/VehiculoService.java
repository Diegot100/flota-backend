package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.VehiculoRequest;
import cl.transportesrapido.flota.dto.VehiculoResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.exception.ReglaNegocioException;
import cl.transportesrapido.flota.model.EstadoVehiculo;
import cl.transportesrapido.flota.model.Vehiculo;
import cl.transportesrapido.flota.repository.VehiculoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculos;

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listar() {
        return vehiculos.findAll().stream().map(VehiculoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> alertasMantencion() {
        return vehiculos.findAll().stream()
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
        vehiculos.delete(v);
        vehiculos.flush();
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
