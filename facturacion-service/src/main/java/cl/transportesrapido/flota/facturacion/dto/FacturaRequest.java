package cl.transportesrapido.flota.facturacion.dto;

import cl.transportesrapido.flota.facturacion.model.FormaPago;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FacturaRequest(
        @NotNull(message = "El viaje es obligatorio") Long viajeId,
        @Min(value = 0, message = "El descuento no puede ser negativo")
        @Max(value = 50, message = "El descuento máximo es 50%")
        Integer descuentoPct,
        @NotNull(message = "La forma de pago es obligatoria") FormaPago formaPago,
        @Size(max = 300, message = "La observación no puede superar 300 caracteres") String observacion) {
}
