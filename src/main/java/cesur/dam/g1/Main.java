package cesur.dam.g1;

import cesur.dam.g1.models.MascotaRecord;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {

    static void main() {

        System.out.println("-".repeat(80));
        System.out.println("H1 leerMascotas");

        FicherosService ficherosService = new FicherosService();
        List<MascotaRecord> mascotas = ficherosService.leerMascotas("mascotas.json");
        mascotas.forEach(System.out::println);

        System.out.println("-".repeat(80));
        System.out.println("H2 generarAgenda");

        String agendaConVisitas = ficherosService.generarAgenda(mascotas, LocalDate.of(2026, 11, 20));
        System.out.println("Agenda generada en " + agendaConVisitas);

        String agendaSinVisitas = ficherosService.generarAgenda(mascotas, LocalDate.of(2025, 1, 10));
        System.out.println("Agenda generada en " + agendaSinVisitas);

        System.out.println("-".repeat(80));
        System.out.println("H3 importarMascotas");

        JdbcService jdbcService = new JdbcService();
        System.out.println("Primera importación: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");
        System.out.println("Segunda importación: " + jdbcService.importarMascotas(mascotas) + " mascotas insertadas");

        System.out.println("-".repeat(80));
        System.out.println("H4 registrarVisita");

        boolean registrada = jdbcService.registrarVisita(1, LocalDate.of(2026, 12, 11), "Vacunación", new BigDecimal("40.00"));
        System.out.println("Visita para la mascota 1: " + (registrada ? "registrada" : "mascota no encontrada"));

        boolean noRegistrada = jdbcService.registrarVisita(99, LocalDate.of(2026, 12, 11), "Revisión", new BigDecimal("30.00"));
        System.out.println("Visita para la mascota 99: " + (noRegistrada ? "registrada" : "mascota no encontrada"));

        System.out.println("-".repeat(80));
        System.out.println("H5 facturacionPorMascota");

        Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorMascota();
        facturacion.forEach((id, total) -> System.out.println("Mascota " + id + ": " + total + " €"));
    }
}
