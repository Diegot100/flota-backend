package cl.transportesrapido.flota.mantenciones.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.mantenciones.client.EstadoVehiculo;
import cl.transportesrapido.flota.mantenciones.client.VehiculoInterno;
import cl.transportesrapido.flota.mantenciones.client.VehiculosClient;
import cl.transportesrapido.flota.mantenciones.dto.MantencionRequest;
import cl.transportesrapido.flota.mantenciones.dto.MantencionResponse;
import cl.transportesrapido.flota.mantenciones.model.EstadoMantencion;
import cl.transportesrapido.flota.mantenciones.model.Mantencion;
import cl.transportesrapido.flota.mantenciones.repository.MantencionRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MantencionService {

    private final MantencionRepository mantenciones;
    private final VehiculosClient vehiculos;

    @Transactional(readOnly = true)
    public List<MantencionResponse> listar(String patente) {
        List<Mantencion> base = patente == null || patente.isBlank()
                ? mantenciones.findAll(Sort.by("id"))
                : mantenciones.findByPatenteOrderByIdAsc(normalizar(patente));
        return base.stream().map(MantencionResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public MantencionResponse obtener(Long id) {
        return MantencionResponse.de(buscar(id));
    }

    @Transactional
    public MantencionResponse registrar(MantencionRequest req) {
        String patente = normalizar(req.patente());
        VehiculoInterno vehiculo = vehiculos.obtener(patente);
        LocalDate fecha = req.fecha() == null ? LocalDate.now() : req.fecha();
        boolean programada = fecha.isAfter(LocalDate.now());

        if (!programada) {
            validarVehiculoLibre(vehiculo);
        }

        Mantencion m = new Mantencion();
        m.setPatente(patente);
        m.setTipo(req.tipo());
        m.setDetalle(req.detalle().trim());
        m.setFecha(fecha);
        m.setEstado(programada ? EstadoMantencion.PROGRAMADO : EstadoMantencion.EN_CURSO);
        Mantencion guardada = mantenciones.saveAndFlush(m);

        if (!programada) {
            vehiculos.cambiarEstado(patente, EstadoVehiculo.EN_MANTENIMIENTO);
        }
        return MantencionResponse.de(guardada);
    }

    @Transactional
    public MantencionResponse actualizar(Long id, MantencionRequest req) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede modificar una mantención PROGRAMADA");
        }
        String patente = normalizar(req.patente());
        vehiculos.obtener(patente);
        LocalDate fecha = req.fecha() == null ? m.getFecha() : req.fecha();
        if (!fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de una mantención programada debe ser futura; para comenzarla usa la acción iniciar");
        }
        m.setPatente(patente);
        m.setTipo(req.tipo());
        m.setDetalle(req.detalle().trim());
        m.setFecha(fecha);
        return MantencionResponse.de(m);
    }

    @Transactional
    public void eliminar(Long id) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede eliminar una mantención PROGRAMADA");
        }
        mantenciones.delete(m);
    }

    @Transactional
    public MantencionResponse iniciar(Long id) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede iniciar una mantención PROGRAMADA");
        }
        validarVehiculoLibre(vehiculos.obtener(m.getPatente()));
        m.setEstado(EstadoMantencion.EN_CURSO);
        mantenciones.flush();
        vehiculos.cambiarEstado(m.getPatente(), EstadoVehiculo.EN_MANTENIMIENTO);
        return MantencionResponse.de(m);
    }

    @Transactional
    public MantencionResponse cerrar(Long id) {
        Mantencion m = buscar(id);
        if (m.getEstado() != EstadoMantencion.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede cerrar una mantención EN_CURSO");
        }
        m.setEstado(EstadoMantencion.TERMINADA);
        mantenciones.flush();
        vehiculos.mantencionCompletada(m.getPatente());
        return MantencionResponse.de(m);
    }

    private void validarVehiculoLibre(VehiculoInterno vehiculo) {
        if (vehiculo.estado() == EstadoVehiculo.EN_VIAJE) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.patente() + " está en viaje y no puede ingresar a mantención");
        }
    }

    private String normalizar(String patente) {
        return patente.trim().toUpperCase();
    }

    private Mantencion buscar(Long id) {
        return mantenciones.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mantención", id));
    }
}
