package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.TipoServicioResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.repository.TipoServicioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TipoServicioService {

    private final TipoServicioRepository servicios;

    @Transactional(readOnly = true)
    public List<TipoServicioResponse> listar() {
        return servicios.findAll().stream().map(TipoServicioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TipoServicioResponse obtener(String codigo) {
        return servicios.findById(codigo)
                .map(TipoServicioResponse::de)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio", codigo));
    }
}
