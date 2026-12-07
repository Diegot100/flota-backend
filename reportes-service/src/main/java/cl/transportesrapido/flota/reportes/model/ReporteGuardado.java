package cl.transportesrapido.flota.reportes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reportes_guardados")
@Getter
@Setter
@NoArgsConstructor
public class ReporteGuardado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false)
    private LocalDate desde;

    @Column(nullable = false)
    private LocalDate hasta;

    @Column(nullable = false, length = 60)
    private String generadoPor;

    @Column(nullable = false)
    private LocalDateTime generadoEn;

    @Column(nullable = false)
    private int facturasEmitidas;

    @Column(nullable = false)
    private long total;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String contenido;
}
