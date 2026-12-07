package cl.transportesrapido.flota.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tipos_servicio")
@Getter
@Setter
@NoArgsConstructor
public class TipoServicio {

    @Id
    @Column(length = 10)
    private String codigo;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Column(nullable = false)
    private int tarifaBase;

    @Column(nullable = false)
    private int tarifaKm;
}
