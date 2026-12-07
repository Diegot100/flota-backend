package cl.transportesrapido.flota.viajes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cargas_combustible")
@Getter
@Setter
@NoArgsConstructor
public class CargaCombustible {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehiculo_patente", nullable = false, length = 10)
    private String patente;

    @Column(name = "conductor_id")
    private Long conductorId;

    @Column(name = "viaje_id", nullable = false)
    private Long viajeId;

    @Column(nullable = false)
    private double litros;

    @Column(nullable = false)
    private int costo;

    @Column(nullable = false)
    private LocalDate fecha;
}
