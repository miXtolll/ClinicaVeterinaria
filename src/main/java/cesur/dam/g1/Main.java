package cesur.dam.g1;

import cesur.dam.g1.models.Mascota;
import cesur.dam.g1.models.MascotaRecord;
import cesur.dam.g1.models.Visita;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.HibernateService;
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

        System.out.println("-".repeat(80));
        System.out.println("H6 guardarMascotaConVisitas");

        HibernateService hibernateService = new HibernateService();

        Mascota toby = new Mascota();
        toby.setNombre("Toby");
        toby.setEspecie("Perro");
        toby.setFechaNacimiento(LocalDate.of(2024, 3, 5));
        toby.setNombreDueno("Lucía Torres");
        toby.setTelefonoDueno("699555111");

        Visita v1 = new Visita();
        v1.setFecha(LocalDate.of(2026, 10, 2));
        v1.setMotivo("Primera vacuna");
        v1.setImporte(new BigDecimal("30.00"));
        toby.addVisita(v1);

        Visita v2 = new Visita();
        v2.setFecha(LocalDate.of(2026, 11, 6));
        v2.setMotivo("Desparasitación");
        v2.setImporte(new BigDecimal("25.00"));
        toby.addVisita(v2);

        hibernateService.guardarMascotaConVisitas(toby);
        System.out.println(toby);

        System.out.println("-".repeat(80));
        System.out.println("H7 buscarFichaCompleta");

        System.out.println(hibernateService.buscarFichaCompleta(toby.getId()));
        System.out.println(hibernateService.buscarFichaCompleta(1));
        System.out.println(hibernateService.buscarFichaCompleta(9999));

        System.out.println("-".repeat(80));
        System.out.println("H8 moverVisita");

        hibernateService.moverVisita(v2.getId(), 1);
        System.out.println(hibernateService.buscarFichaCompleta(toby.getId()));
        System.out.println(hibernateService.buscarFichaCompleta(1));

        hibernateService.moverVisita(9999, 1);
        hibernateService.moverVisita(v1.getId(), 9999);
        System.out.println(hibernateService.buscarFichaCompleta(toby.getId()));

        System.out.println("-".repeat(80));
        System.out.println("H9 visitasCaras");

        hibernateService.visitasCaras(new BigDecimal("30.00")).forEach(v ->
                System.out.println(v.getFecha() + " - " + v.getMotivo() + " - " + v.getImporte() + " € - "
                        + v.getMascota().getNombre() + " (" + v.getMascota().getNombreDueno() + ")"));

        System.out.println("Visitas de más de 1000 €: " + hibernateService.visitasCaras(new BigDecimal("1000.00")).size());
    }
}
