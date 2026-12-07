package cl.transportesrapido.flota.catalogo.service;

import cl.transportesrapido.flota.catalogo.dto.TipoServicioRequest;
import cl.transportesrapido.flota.catalogo.dto.TipoServicioResponse;
import cl.transportesrapido.flota.catalogo.model.TipoServicio;
import cl.transportesrapido.flota.catalogo.repository.TipoServicioRepository;
import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.interno.ViajesUso;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TipoServicioService {

    private final TipoServicioRepository servicios;
    private final ViajesUso viajesUso;

    @Transactional(readOnly = true)
    public List<TipoServicioResponse> listar() {
        return servicios.findAll(Sort.by("codigo")).stream().map(TipoServicioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TipoServicioResponse obtener(String codigo) {
        return TipoServicioResponse.de(buscar(codigo));
    }

    @Transactional
    public TipoServicioResponse crear(TipoServicioRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        if (servicios.existsById(codigo)) {
            throw new ReglaNegocioException("Ya existe un servicio con el código " + codigo);
        }
        TipoServicio s = new TipoServicio();
        s.setCodigo(codigo);
        aplicar(s, req);
        return TipoServicioResponse.de(servicios.save(s));
    }

    @Transactional
    public TipoServicioResponse actualizar(String codigo, TipoServicioRequest req) {
        TipoServicio s = buscar(codigo);
        if (!s.getCodigo().equalsIgnoreCase(req.codigo().trim())) {
            throw new ReglaNegocioException("El código del cuerpo no coincide con el de la URL");
        }
        aplicar(s, req);
        return TipoServicioResponse.de(s);
    }

    @Transactional
    public void eliminar(String codigo) {
        TipoServicio s = buscar(codigo);
        if (viajesUso.servicioEnUso(s.getCodigo())) {
            throw new ReglaNegocioException("No se puede eliminar el servicio porque tiene viajes asociados");
        }
        servicios.delete(s);
        servicios.flush();
    }

    private void aplicar(TipoServicio s, TipoServicioRequest req) {
        s.setNombre(req.nombre().trim());
        s.setDescripcion(req.descripcion().trim());
        s.setTarifaBase(req.tarifaBase());
        s.setTarifaKm(req.tarifaKm());
    }

    private TipoServicio buscar(String codigo) {
        return servicios.findById(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio", codigo));
    }
}
