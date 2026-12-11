package cesur.dam.g1.models;

import java.time.LocalDate;
import java.util.List;

/**
 * Mascota leída del JSON, con sus visitas.
 */
public record MascotaRecord(Integer id,
                            String nombre,
                            String especie,
                            LocalDate fechaNacimiento,
                            String nombreDueno,
                            String telefonoDueno,
                            LocalDate ultimaVisita,
                            List<VisitaRecord> visitas) {
}
