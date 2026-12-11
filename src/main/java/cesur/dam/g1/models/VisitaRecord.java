package cesur.dam.g1.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Visita leída del JSON.
 */
public record VisitaRecord(Integer id, LocalDate fecha, String motivo, BigDecimal importe) {
}
