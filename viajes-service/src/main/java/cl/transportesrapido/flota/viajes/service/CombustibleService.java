package cl.transportesrapido.flota.viajes.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.viajes.dto.CombustibleRequest;
import cl.transportesrapido.flota.viajes.dto.CombustibleResponse;
import cl.transportesrapido.flota.viajes.model.CargaCombustible;
import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.model.Viaje;
import cl.transportesrapido.flota.viajes.repository.CargaCombustibleRepository;
import cl.transportesrapido.flota.viajes.repository.ViajeRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CombustibleService {

    private final CargaCombustibleRepository cargas;
    private final ViajeRepository viajes;

    @Transactional(readOnly = true)
    public List<CombustibleResponse> listar(String patente, Long conductorId) {
        boolean filtraPatente = patente != null && !patente.isBlank();
        List<CargaCombustible> base;
        if (conductorId != null) {
            base = cargas.findByConductorIdOrderByIdAsc(conductorId);
        } else if (filtraPatente) {
            base = cargas.findByPatenteOrderByIdAsc(patente.trim().toUpperCase());
        } else {
            base = cargas.findAll(Sort.by("id"));
        }
        return base.stream()
                .filter(c -> !filtraPatente || c.getPatente().equalsIgnoreCase(patente.trim()))
                .map(CombustibleResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CombustibleResponse obtener(Long id) {
        return CombustibleResponse.de(buscar(id));
    }

    @Transactional
    public CombustibleResponse registrar(CombustibleRequest req) {
        Viaje viaje = viajes.findById(req.viajeId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Viaje", req.viajeId()));
        if (viaje.getPatente() == null || viaje.getEstado() == EstadoViaje.CANCELADO) {
            throw new ReglaNegocioException("El viaje no tiene un vehículo asignado para registrar combustible");
        }
        CargaCombustible c = new CargaCombustible();
        c.setViajeId(viaje.getId());
        c.setPatente(viaje.getPatente());
        c.setConductorId(viaje.getConductorId());
        c.setLitros(req.litros());
        c.setCosto(req.costo());
        c.setFecha(req.fecha() == null ? LocalDate.now() : req.fecha());
        return CombustibleResponse.de(cargas.save(c));
    }

    @Transactional
    public CombustibleResponse actualizar(Long id, CombustibleRequest req) {
        CargaCombustible c = buscar(id);
        if (!c.getViajeId().equals(req.viajeId())) {
            throw new ReglaNegocioException("No se puede cambiar el viaje de una carga de combustible");
        }
        c.setLitros(req.litros());
        c.setCosto(req.costo());
        c.setFecha(req.fecha() == null ? c.getFecha() : req.fecha());
        return CombustibleResponse.de(c);
    }

    @Transactional
    public void eliminar(Long id) {
        cargas.delete(buscar(id));
    }

    private CargaCombustible buscar(Long id) {
        return cargas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Carga de combustible", id));
    }
}
