package cl.transportesrapido.flota.viajes.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "viajes")
@Getter
@Setter
@NoArgsConstructor
public class Viaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false, length = 100)
    private String clienteNombre;

    @Column(nullable = false, length = 100)
    private String origen;

    @Column(nullable = false, length = 100)
    private String destino;

    @Column(name = "servicio_codigo", nullable = false, length = 10)
    private String servicioCodigo;

    @Column(nullable = false, length = 60)
    private String servicioNombre;

    @Column(nullable = false, length = 200)
    private String carga;

    @Column(nullable = false)
    private int kmEstimado;

    @Column(nullable = false)
    private int costo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoViaje estado = EstadoViaje.SOLICITADO;

    @Column(name = "vehiculo_patente", length = 10)
    private String patente;

    @Column(name = "conductor_id")
    private Long conductorId;

    @Column(length = 100)
    private String conductorNombre;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(length = 150)
    private String ubicacion;

    @Column(length = 10)
    private String ubicacionHora;

    @Column(nullable = false)
    private boolean retrasado = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "viaje_novedades", joinColumns = @JoinColumn(name = "viaje_id"))
    @Column(name = "texto", length = 500)
    private List<String> novedades = new ArrayList<>();
}
