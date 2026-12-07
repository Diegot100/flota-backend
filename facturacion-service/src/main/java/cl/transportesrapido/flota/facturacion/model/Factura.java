package cl.transportesrapido.flota.facturacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "facturas")
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "viaje_id", nullable = false)
    private Long viajeId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false, length = 100)
    private String clienteNombre;

    @Column(nullable = false, length = 10)
    private String servicioCodigo;

    @Column(nullable = false, length = 60)
    private String servicioNombre;

    @Column(nullable = false, length = 250)
    private String descripcion;

    @Column(nullable = false)
    private int montoBase;

    @Column(nullable = false)
    private int descuentoPct;

    @Column(nullable = false)
    private int neto;

    @Column(nullable = false)
    private int iva;

    @Column(nullable = false)
    private int total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormaPago formaPago;

    @Column(length = 300)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoFactura estado = EstadoFactura.BORRADOR;

    @Column(nullable = false)
    private LocalDate fechaCreacion;

    private LocalDate fechaEmision;

    @Column(length = 300)
    private String motivoAnulacion;

    private LocalDate fechaAnulacion;
}
