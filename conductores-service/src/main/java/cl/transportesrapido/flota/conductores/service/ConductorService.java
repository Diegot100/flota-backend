package cl.transportesrapido.flota.conductores.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.interno.ViajesUso;
import cl.transportesrapido.flota.conductores.dto.CambioEstadoConductorRequest;
import cl.transportesrapido.flota.conductores.dto.ConductorRequest;
import cl.transportesrapido.flota.conductores.dto.ConductorResponse;
import cl.transportesrapido.flota.conductores.model.Conductor;
import cl.transportesrapido.flota.conductores.model.EstadoConductor;
import cl.transportesrapido.flota.conductores.repository.ConductorRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConductorService {

    private final ConductorRepository conductores;
    private final ViajesUso viajesUso;

    @Transactional(readOnly = true)
    public List<ConductorResponse> listar() {
        return conductores.findAll(Sort.by("id")).stream().map(ConductorResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ConductorResponse obtener(Long id) {
        return ConductorResponse.de(buscar(id));
    }

    @Transactional
    public ConductorResponse crear(ConductorRequest req) {
        if (req.estado() == EstadoConductor.EN_VIAJE) {
            throw new ReglaNegocioException("El estado EN_VIAJE solo lo asigna el sistema al asignar un viaje");
        }
        Conductor c = new Conductor();
        c.setNombre(req.nombre().trim());
        c.setLicencia(req.licencia().trim());
        c.setEstado(req.estado() == null ? EstadoConductor.DISPONIBLE : req.estado());
        return ConductorResponse.de(conductores.save(c));
    }

    @Transactional
    public ConductorResponse actualizar(Long id, ConductorRequest req) {
        Conductor c = buscar(id);
        if (req.estado() != null && req.estado() != c.getEstado()) {
            if (req.estado() == EstadoConductor.EN_VIAJE || c.getEstado() == EstadoConductor.EN_VIAJE) {
                throw new ReglaNegocioException("El estado EN_VIAJE lo gestiona el sistema según los viajes asignados");
            }
            c.setEstado(req.estado());
        }
        c.setNombre(req.nombre().trim());
        c.setLicencia(req.licencia().trim());
        return ConductorResponse.de(c);
    }

    @Transactional
    public void eliminar(Long id) {
        Conductor c = buscar(id);
        if (c.getEstado() == EstadoConductor.EN_VIAJE) {
            throw new ReglaNegocioException("No se puede eliminar un conductor que está en viaje");
        }
        if (viajesUso.conductorEnUso(id)) {
            throw new ReglaNegocioException("No se puede eliminar el conductor porque tiene viajes o cargas de combustible asociados");
        }
        conductores.delete(c);
        conductores.flush();
    }

    @Transactional
    public ConductorResponse cambiarEstado(Long id, CambioEstadoConductorRequest req) {
        Conductor c = buscar(id);
        c.setEstado(req.estado());
        if (req.viajeCompletado()) {
            c.setViajesCompletados(c.getViajesCompletados() + 1);
        }
        return ConductorResponse.de(c);
    }

    private Conductor buscar(Long id) {
        return conductores.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Conductor", id));
    }
}
