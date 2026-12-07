package cl.transportesrapido.flota.clientes.dto;

import cl.transportesrapido.flota.clientes.model.Cliente;

public record ClienteResponse(Long id, String nombre) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombre());
    }
}
