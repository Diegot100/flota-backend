package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.ClienteRequest;
import cl.transportesrapido.flota.dto.ClienteResponse;
import cl.transportesrapido.flota.exception.RecursoNoEncontradoException;
import cl.transportesrapido.flota.model.Cliente;
import cl.transportesrapido.flota.repository.ClienteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clientes;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clientes.findAll().stream().map(ClienteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.de(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest req) {
        Cliente c = new Cliente();
        c.setNombre(req.nombre().trim());
        return ClienteResponse.de(clientes.save(c));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest req) {
        Cliente c = buscar(id);
        c.setNombre(req.nombre().trim());
        return ClienteResponse.de(c);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente c = buscar(id);
        clientes.delete(c);
        clientes.flush();
    }

    private Cliente buscar(Long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente", id));
    }
}
