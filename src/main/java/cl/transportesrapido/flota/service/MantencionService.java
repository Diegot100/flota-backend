package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.MantencionRequest;
import cl.transportesrapido.flota.dto.MantencionResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.exception.ReglaNegocioException;
import cl.transportesrapido.flota.model.EstadoMantencion;
import cl.transportesrapido.flota.model.EstadoVehiculo;
import cl.transportesrapido.flota.model.Mantencion;
import cl.transportesrapido.flota.model.Vehiculo;
import cl.transportesrapido.flota.repository.MantencionRepository;
import cl.transportesrapido.flota.repository.VehiculoRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MantencionService {

    private final MantencionRepository mantenciones;
    private final VehiculoRepository vehiculos;

    @Transactional(readOnly = true)
    public List<MantencionResponse> listar(String patente) {
        List<Mantencion> base = patente == null || patente.isBlank()
                ? mantenciones.findAll()
                : mantenciones.findByVehiculoPatente(patente.trim().toUpperCase());
        return base.stream()
                .sorted(Comparator.comparing(Mantencion::getId))
                .map(MantencionResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public MantencionResponse obtener(Long id) {
        return MantencionResponse.de(buscar(id));
    }

    @Transactional
    public MantencionResponse registrar(MantencionRequest req) {
        Vehiculo vehiculo = vehiculos.findById(req.patente().trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo", req.patente()));
        LocalDate fecha = req.fecha() == null ? LocalDate.now() : req.fecha();
        boolean programada = fecha.isAfter(LocalDate.now());

        if (!programada) {
            validarVehiculoLibre(vehiculo);
        }

        Mantencion m = new Mantencion();
        m.setVehiculo(vehiculo);
        m.setTipo(req.tipo());
        m.setDetalle(req.detalle().trim());
        m.setFecha(fecha);
        if (programada) {
            m.setEstado(EstadoMantencion.PROGRAMADO);
        } else {
            m.setEstado(EstadoMantencion.EN_CURSO);
            vehiculo.setEstado(EstadoVehiculo.EN_MANTENIMIENTO);
        }
        return MantencionResponse.de(mantenciones.save(m));
    }

    @Transactional
    public MantencionResponse iniciar(Long id) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede iniciar una mantención PROGRAMADA");
        }
        validarVehiculoLibre(m.getVehiculo());
        m.getVehiculo().setEstado(EstadoVehiculo.EN_MANTENIMIENTO);
        m.setEstado(EstadoMantencion.EN_CURSO);
        return MantencionResponse.de(m);
    }

    @Transactional
    public MantencionResponse cerrar(Long id) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede cerrar una mantención EN_CURSO");
        }
        Vehiculo vehiculo = m.getVehiculo();
        vehiculo.setEstado(EstadoVehiculo.DISPONIBLE);
        vehiculo.setKmUltMant(vehiculo.getKm());
        m.setEstado(EstadoMantencion.TERMINADA);
        return MantencionResponse.de(m);
    }

    private void validarVehiculoLibre(Vehiculo vehiculo) {
        if (vehiculo.getEstado() == EstadoVehiculo.EN_VIAJE) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " está en viaje y no puede ingresar a mantención");
        }
    }

    private Mantencion buscar(Long id) {
        return mantenciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mantención", id));
    }
}
