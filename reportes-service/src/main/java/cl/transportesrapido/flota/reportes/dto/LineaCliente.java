package cl.transportesrapido.flota.reportes.dto;

public record LineaCliente(Long clienteId, String clienteNombre, int facturas, long total) {
}
