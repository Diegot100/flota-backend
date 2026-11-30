package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.TipoServicio;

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
