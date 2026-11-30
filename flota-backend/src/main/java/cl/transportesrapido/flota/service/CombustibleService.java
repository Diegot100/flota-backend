package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.CombustibleRequest;
import cl.transportesrapido.flota.dto.CombustibleResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.exception.ReglaNegocioException;
import cl.transportesrapido.flota.model.CargaCombustible;
import cl.transportesrapido.flota.model.EstadoViaje;
import cl.transportesrapido.flota.model.Viaje;
import cl.transportesrapido.flota.repository.CargaCombustibleRepository;
import cl.transportesrapido.flota.repository.ViajeRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
            base = cargas.findByConductorId(conductorId);
        } else if (filtraPatente) {
            base = cargas.findByVehiculoPatente(patente.trim().toUpperCase());
        } else {
            base = cargas.findAll();
        }
        return base.stream()
                .filter(c -> !filtraPatente || c.getVehiculo().getPatente().equalsIgnoreCase(patente.trim()))
                .sorted(Comparator.comparing(CargaCombustible::getId))
                .map(CombustibleResponse::de)
                .toList();
    }

    @Transactional
    public CombustibleResponse registrar(CombustibleRequest req) {
        Viaje viaje = viajes.findById(req.viajeId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Viaje", req.viajeId()));
        if (viaje.getVehiculo() == null || viaje.getEstado() == EstadoViaje.CANCELADO) {
            throw new ReglaNegocioException("El viaje no tiene un vehículo asignado para registrar combustible");
        }
        CargaCombustible c = new CargaCombustible();
        c.setViaje(viaje);
        c.setVehiculo(viaje.getVehiculo());
        c.setConductor(viaje.getConductor());
        c.setLitros(req.litros());
        c.setCosto(req.costo());
        c.setFecha(req.fecha() == null ? LocalDate.now() : req.fecha());
        return CombustibleResponse.de(cargas.save(c));
    }
}
