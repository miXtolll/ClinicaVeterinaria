package cesur.dam.g1.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa una mascota de la clínica.
 * Se guarda en la tabla mascota y tiene la lista de sus visitas.
 * La relación con Visita es bidireccional: una mascota tiene muchas visitas.
 */
@Data
@Entity
@Table(name = "mascota")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "especie", nullable = false)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false)
    private String nombreDueno;

    @Column(name = "telefono_dueno")
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    /**
     * Visitas de la mascota. mappedBy indica que la relación la lleva el atributo mascota de Visita.
     * Es LAZY para no cargar las visitas si no hacen falta, y con cascade PERSIST
     * al guardar la mascota se guardan también sus visitas nuevas.
     */
    @OneToMany(mappedBy = "mascota",
            fetch = FetchType.LAZY,
            cascade = CascadeType.PERSIST)
    private List<Visita> visitas = new ArrayList<>();

    /**
     * Añade una visita a la mascota y deja enlazados los dos lados de la relación.
     *
     * @param v visita que se añade
     */
    public void addVisita(Visita v) {
        v.setMascota(this);
        this.visitas.add(v);
    }

    /**
     * Quita una visita de la mascota y deja la visita sin mascota.
     *
     * @param v visita que se quita
     */
    public void removeVisita(Visita v) {
        this.visitas.remove(v);
        v.setMascota(null);
    }

    /**
     * Compara dos mascotas por sus datos, sin la lista de visitas,
     * para no entrar en bucle con el equals de Visita.
     *
     * @param o objeto con el que se compara
     * @return true si son la misma mascota
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Mascota mascota = (Mascota) o;
        return Objects.equals(id, mascota.id) && Objects.equals(nombre, mascota.nombre)
                && Objects.equals(especie, mascota.especie) && Objects.equals(nombreDueno, mascota.nombreDueno);
    }
}
