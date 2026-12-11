package cesur.dam.g1;

import cesur.dam.g1.models.MascotaRecord;
import cesur.dam.g1.services.FicherosService;

import java.util.List;

public class Main {

    static void main() {

        System.out.println("-".repeat(80));
        System.out.println("H1 leerMascotas");

        FicherosService ficherosService = new FicherosService();
        List<MascotaRecord> mascotas = ficherosService.leerMascotas("mascotas.json");
        mascotas.forEach(System.out::println);
    }
}
