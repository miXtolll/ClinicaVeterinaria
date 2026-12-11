package cesur.dam.g1.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa una visita de una mascota.
 * Se guarda en la tabla visita y cada visita pertenece a una mascota.
 */
@Data
@Entity
@Table(name = "visita")
public class Visita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "motivo")
    private String motivo;

    /**
     * Importe de la visita. Es BigDecimal porque en la tabla es DECIMAL(8,2).
     */
    @Column(name = "importe", nullable = false)
    private BigDecimal importe;

    /**
     * Mascota a la que pertenece la visita. Es el lado propietario de la relación,
     * el que tiene la columna mascota_id. Es EAGER para tener siempre la mascota de la visita.
     */
    @ManyToOne(
            fetch = FetchType.EAGER,
            optional = false
    )
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;

    /**
     * Muestra la visita con el nombre de la mascota, no la mascota entera,
     * para que no haya un bucle con el toString de Mascota.
     *
     * @return texto con los datos de la visita
     */
    @Override
    public String toString() {
        return "Visita{" +
                "id=" + id +
                ", fecha=" + fecha +
                ", motivo='" + motivo + '\'' +
                ", importe=" + importe +
                ", mascota=" + mascota.getNombre() +
                '}';
    }
}
