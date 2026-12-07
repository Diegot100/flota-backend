package cl.transportesrapido.flota.clientes.service;

import cl.transportesrapido.flota.clientes.dto.ClienteRequest;
import cl.transportesrapido.flota.clientes.dto.ClienteResponse;
import cl.transportesrapido.flota.clientes.model.Cliente;
import cl.transportesrapido.flota.clientes.repository.ClienteRepository;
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
public class ClienteService {

    private final ClienteRepository clientes;
    private final ViajesUso viajesUso;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clientes.findAll(Sort.by("id")).stream().map(ClienteResponse::de).toList();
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
        if (viajesUso.clienteEnUso(id)) {
            throw new ReglaNegocioException("No se puede eliminar el cliente porque tiene viajes asociados");
        }
        clientes.delete(c);
        clientes.flush();
    }

    private Cliente buscar(Long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente", id));
    }
}
