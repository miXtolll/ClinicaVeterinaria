package cesur.dam.g1;

import cesur.dam.g1.models.MascotaRecord;
import cesur.dam.g1.services.FicherosService;

import java.time.LocalDate;
import java.util.List;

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
    }
}
