package cl.transportesrapido.flota.catalogo.dto;

import cl.transportesrapido.flota.catalogo.model.TipoServicio;

public record TipoServicioResponse(
        String codigo,
        String nombre,
        String descripcion,
        int tarifaBase,
        int tarifaKm) {

    public static TipoServicioResponse de(TipoServicio s) {
        return new TipoServicioResponse(s.getCodigo(), s.getNombre(), s.getDescripcion(), s.getTarifaBase(), s.getTarifaKm());
    }
}
